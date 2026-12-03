import java.nio.file.*;
import org.objectweb.asm.*;
public class StripParams {
  public static void main(String[] args) throws Exception {
    Path root=Paths.get(args[0]);
    try(java.util.stream.Stream<Path> files=Files.walk(root)){
      files.filter(p->p.toString().endsWith(".class")).forEach(p->{
        try { byte[] in=Files.readAllBytes(p); ClassReader cr=new ClassReader(in); ClassWriter cw=new ClassWriter(0);
          cr.accept(new ClassVisitor(Opcodes.ASM9,cw){
            @Override public MethodVisitor visitMethod(int a,String n,String d,String s,String[] e){ MethodVisitor mv=super.visitMethod(a,n,d,s,e); return new MethodVisitor(Opcodes.ASM9,mv){ @Override public void visitParameter(String name,int access){} }; }
          },0); Files.write(p,cw.toByteArray());
        } catch(Exception e){throw new RuntimeException(e);}
      });
    }
  }
}
