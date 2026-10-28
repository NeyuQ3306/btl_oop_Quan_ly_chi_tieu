import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

/** Bounded, local-only shadow normalization and small-angle deskew. No OCR answers. */
public final class ReceiptImagePreparation {
    private ReceiptImagePreparation() {}
    public static Path prepare(Path source) throws IOException, InterruptedException {
        BufferedImage input;
        try (ImageInputStream stream = ImageIO.createImageInputStream(source.toFile())) {
            if (stream == null) throw new IOException("Không đọc được ảnh.");
            var readers = ImageIO.getImageReaders(stream);
            if (!readers.hasNext()) throw new IOException("Định dạng ảnh chưa được hỗ trợ.");
            ImageReader reader = readers.next();
            try {
                reader.setInput(stream);
                long pixels = (long)reader.getWidth(0) * reader.getHeight(0);
                if (reader.getWidth(0)<32 || reader.getHeight(0)<32 || reader.getWidth(0)>24000 || reader.getHeight(0)>24000
                        || reader.getWidth(0)>20L*reader.getHeight(0) || reader.getHeight(0)>20L*reader.getWidth(0) || pixels > 40_000_000) throw new IOException("Ảnh vượt 40 triệu điểm ảnh.");
                input = reader.read(0);
            } finally { reader.dispose(); }
        }
        input = cropPaper(input);
        int w = Math.min(2000, Math.max(1200, input.getWidth()));
        int h = (int)Math.round(input.getHeight() * (double)w / input.getWidth());
        if ((long)w*h > 10_000_000) { double s=Math.sqrt(10_000_000.0/(w*(double)h));w=(int)(w*s);h=(int)(h*s); }
        BufferedImage scaled = new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);
        Graphics2D g=scaled.createGraphics();g.setColor(Color.WHITE);g.fillRect(0,0,w,h);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.drawImage(input,0,0,w,h,null);g.dispose();
        int[] gray = new int[w*h]; long[] sums = new long[(w+1)*(h+1)];
        for (int y=0;y<h;y++) { check();long row=0;for(int x=0;x<w;x++) {
            int rgb=scaled.getRGB(x,y);int v=(77*((rgb>>16)&255)+150*((rgb>>8)&255)+29*(rgb&255))>>8;
            gray[y*w+x]=v;row+=v;sums[(y+1)*(w+1)+x+1]=sums[y*(w+1)+x+1]+row;
        }}
        int radius=Math.max(15,w/60);
        for(int y=0;y<h;y++) {check();for(int x=0;x<w;x++) {
            int x0=Math.max(0,x-radius),x1=Math.min(w,x+radius+1),y0=Math.max(0,y-radius),y1=Math.min(h,y+radius+1);
            double mean=(sums[y1*(w+1)+x1]-sums[y0*(w+1)+x1]-sums[y1*(w+1)+x0]+sums[y0*(w+1)+x0])/(double)((x1-x0)*(y1-y0));
            int v=(int)Math.min(255,gray[y*w+x]*255.0/Math.max(1,mean));
            scaled.setRGB(x,y,(v<<16)|(v<<8)|v);
        }}
        double angle=deskew(scaled);
        BufferedImage result=new BufferedImage(w+40,h+40,BufferedImage.TYPE_INT_RGB);
        g=result.createGraphics();g.setColor(Color.WHITE);g.fillRect(0,0,w+40,h+40);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.translate(20,20);g.rotate(angle,w/2.0,h/2.0);g.drawImage(scaled,0,0,null);g.dispose();
        Path output=java.nio.file.Files.createTempFile("receipt-normalized-", ".png");
        try { if(!ImageIO.write(result,"png",output.toFile()))throw new IOException("Không ghi được ảnh chuẩn hóa.");return output; }
        catch(IOException ex) {java.nio.file.Files.deleteIfExists(output);throw ex;}
    }
    private static BufferedImage cropPaper(BufferedImage image) throws InterruptedException {
        int w=300,h=Math.max(1,(int)(image.getHeight()*300.0/image.getWidth()));
        boolean[] mask=new boolean[w*h],closed=new boolean[w*h];
        for(int y=0;y<h;y++)for(int x=0;x<w;x++) {
            int rgb=image.getRGB(x*image.getWidth()/w,y*image.getHeight()/h);
            int r=(rgb>>16)&255,g=(rgb>>8)&255,b=rgb&255;
            mask[y*w+x]=Math.max(r,Math.max(g,b))-Math.min(r,Math.min(g,b))<45 && Math.min(r,Math.min(g,b))>65;
        }
        // Majority filter bridges letters without joining distant background regions.
        for(int y=2;y<h-2;y++)for(int x=2;x<w-2;x++) {
            int count=0;for(int dy=-2;dy<=2;dy++)for(int dx=-2;dx<=2;dx++)if(mask[(y+dy)*w+x+dx])count++;
            closed[y*w+x]=count>=14;
        }
        int best=0,bx0=0,by0=0,bx1=w-1,by1=h-1;int[] queue=new int[w*h];
        for(int i=0;i<closed.length;i++)if(closed[i]) {
            check();int head=0,tail=1;queue[0]=i;closed[i]=false;int x0=w,y0=h,x1=0,y1=0;
            while(head<tail) {
                int v=queue[head++],x=v%w,y=v/w;x0=Math.min(x0,x);x1=Math.max(x1,x);y0=Math.min(y0,y);y1=Math.max(y1,y);
                for(int n:new int[]{v-1,v+1,v-w,v+w})if(n>=0&&n<closed.length&&Math.abs(n%w-x)+Math.abs(n/w-y)==1&&closed[n]){closed[n]=false;queue[tail++]=n;}
            }
            if(tail>best){best=tail;bx0=x0;bx1=x1;by0=y0;by1=y1;}
        }
        if(best<w*h*.2 || bx1-bx0<w*.3 || by1-by0<h*.3)return image;
        int x0=Math.max(0,(bx0-2)*image.getWidth()/w),y0=Math.max(0,(by0-2)*image.getHeight()/h);
        int x1=Math.min(image.getWidth(),(bx1+3)*image.getWidth()/w),y1=Math.min(image.getHeight(),(by1+3)*image.getHeight()/h);
        return image.getSubimage(x0,y0,x1-x0,y1-y0);
    }
    private static double deskew(BufferedImage image) throws InterruptedException {
        int w=600,h=(int)(image.getHeight()*600.0/image.getWidth());
        double bestScore=-1,best=0,zero=0;
        for(int step=-24;step<=24;step++) {
            check();double a=Math.toRadians(step*.25),cos=Math.cos(a),sin=Math.sin(a);int[] rows=new int[h+150];
            for(int y=h/10;y<h*8/10;y++)for(int x=w/10;x<w*9/10;x++) {
                int v=image.getRGB(x*image.getWidth()/w,y*image.getHeight()/h)&255;
                if(v<150){int yy=(int)Math.round(sin*(x-w/2.0)+cos*(y-h/2.0)+h/2.0)+75;if(yy>=0&&yy<rows.length)rows[yy]++;}
            }
            double score=0;for(int y=1;y<rows.length;y++){double d=rows[y]-rows[y-1];score+=d*d;}
            if(step==0)zero=score;if(score>bestScore){bestScore=score;best=a;}
        }
        return bestScore>zero*1.15?best:0;
    }
    private static void check() throws InterruptedException {if(Thread.currentThread().isInterrupted())throw new InterruptedException();}
}

