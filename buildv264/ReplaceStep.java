import java.io.File;
import java.util.*;
import com.android.tools.smali.dexlib2.*;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.immutable.*;
import com.android.tools.smali.dexlib2.writer.pool.DexPool;

public class ReplaceStep {
  static ClassDef find(DexFile dex, String type) {
    for (ClassDef c : dex.getClasses()) if (c.getType().equals(type)) return c;
    throw new IllegalStateException("Missing class " + type);
  }
  static Method findStep(ClassDef c) {
    for (Method m : c.getMethods()) if (m.getName().equals("step") && m.getParameterTypes().isEmpty() && m.getReturnType().equals("V")) return m;
    throw new IllegalStateException("Missing step()V in " + c.getType());
  }
  public static void main(String[] args) throws Exception {
    Opcodes op = Opcodes.forApi(28);
    DexFile oldDex = DexFileFactory.loadDexFile(new File(args[0]), op);
    DexFile newDex = DexFileFactory.loadDexFile(new File(args[1]), op);
    ClassDef oldClass = find(oldDex, "Lcom/diablombot/MacroAccessibilityService;");
    ClassDef newClass = find(newDex, "Lcom/diablombot/MacroAccessibilityService;");
    Method oldStep = findStep(oldClass), newStep = findStep(newClass);
    if (oldStep.getImplementation() == null || newStep.getImplementation() == null) throw new IllegalStateException("Step method body missing");
    ImmutableMethod replacement = new ImmutableMethod(newStep.getDefiningClass(), newStep.getName(), newStep.getParameters(), newStep.getReturnType(), newStep.getAccessFlags(), newStep.getAnnotations(), newStep.getHiddenApiRestrictions(), oldStep.getImplementation());
    List<Method> direct = new ArrayList<>(), virtual = new ArrayList<>();
    for (Method m : newClass.getDirectMethods()) direct.add(m.equals(newStep) ? replacement : m);
    for (Method m : newClass.getVirtualMethods()) virtual.add(m.equals(newStep) ? replacement : m);
    boolean found = false;
    for (Method m : direct) if (m.getName().equals("step") && m.getParameterTypes().isEmpty() && m.getReturnType().equals("V")) found = true;
    for (Method m : virtual) if (m.getName().equals("step") && m.getParameterTypes().isEmpty() && m.getReturnType().equals("V")) found = true;
    if (!found) throw new IllegalStateException("Failed to replace step method");
    ClassDef patched = new ImmutableClassDef(newClass.getType(), newClass.getAccessFlags(), newClass.getSuperclass(), newClass.getInterfaces(), newClass.getSourceFile(), newClass.getAnnotations(), newClass.getStaticFields(), newClass.getInstanceFields(), direct, virtual);
    List<ClassDef> classes = new ArrayList<>();
    for (ClassDef c : newDex.getClasses()) classes.add(c.getType().equals(newClass.getType()) ? patched : c);
    DexPool.writeTo(args[2], new ImmutableDexFile(op, classes));
    System.out.println("Replaced MacroAccessibilityService.step()V using v10.114 bytecode; latest class members retained.");
  }
}
