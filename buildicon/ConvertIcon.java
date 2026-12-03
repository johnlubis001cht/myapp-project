import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
public class ConvertIcon {
  public static void main(String[] a) throws Exception {
    BufferedImage src=ImageIO.read(new File(a[0]));
    if(src==null) throw new IllegalArgumentException("Unsupported image");
    BufferedImage out=new BufferedImage(512,512,BufferedImage.TYPE_INT_ARGB);
    Graphics2D g=out.createGraphics();
    g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
    g.setRenderingHint(RenderingHints.KEY_RENDERING,RenderingHints.VALUE_RENDER_QUALITY);
    g.drawImage(src,0,0,512,512,null);g.dispose();
    ImageIO.write(out,"png",new File(a[1]));
  }
}
