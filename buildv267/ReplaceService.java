import java.io.File;
import java.util.*;
import com.android.tools.smali.dexlib2.*;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.immutable.ImmutableDexFile;
import com.android.tools.smali.dexlib2.writer.pool.DexPool;

public class ReplaceService {
  static final String PREFIX = "Lcom/diablombot/MacroAccessibilityService";
  public static void main(String[] args) throws Exception {
    Opcodes op=Opcodes.forApi(28);
    DexFile base=DexFileFactory.loadDexFile(new File(args[0]),op);
    DexFile newer=DexFileFactory.loadDexFile(new File(args[1]),op);
    List<ClassDef> classes=new ArrayList<>();
    Set<String> replaced=new HashSet<>();
    for(ClassDef c:newer.getClasses()) if(c.getType().startsWith(PREFIX)) { classes.add(c); replaced.add(c.getType()); }
    boolean found=false;
    for(ClassDef c:base.getClasses()) {
      if(c.getType().startsWith(PREFIX)) { found=true; if(!replaced.contains(c.getType())) continue; }
      else { classes.add(c); continue; }
    }
    if(!found||!replaced.contains(PREFIX+";")) throw new IllegalStateException("Service class family was not replaced");
    DexPool.writeTo(args[2],new ImmutableDexFile(op,classes));
    System.out.println("Replaced " + replaced.size() + " service classes from current source over v10.133 base.");
  }
}
