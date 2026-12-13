package com.malidev.infiniteportalsfixes.legacy;

import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import net.minecraft.launchwrapper.IClassTransformer;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.MethodNode;

/**
 * Three changes to Infinite Portals Port, made as its classes load. Its book checks always answer that the entity is no
 * book, so a book goes through a nether portal like any item and leaves a neither portal as it is. Its /warp loses the
 * override that let anyone use it, and asks for the permission level of /tp instead. It has no box of infinite books.
 */
public final class Transformer implements IClassTransformer {
    private static final String BOOKS = "com.malidev.infiniteportals.legacy.Books";
    private static final String WARP = "com.malidev.infiniteportals.legacy.WarpCommand";
    private static final String BLOCKS = "com.malidev.infiniteportals.legacy.SnapshotBlocks";
    /** A command's permission check: its readable and its obfuscated name, from 1.9 and before. */
    private static final List<String> PERMISSION = Arrays.asList("checkPermission", "func_184882_a", "canCommandSenderUseCommand", "func_71519_b");

    @Override
    public byte[] transform(String name, String transformedName, byte[] bytes) {
        if (bytes == null || !(BOOKS.equals(transformedName) || WARP.equals(transformedName) || BLOCKS.equals(transformedName))) return bytes;
        ClassNode node = new ClassNode();
        new ClassReader(bytes).accept(node, 0);
        if (BLOCKS.equals(transformedName)) {
            for (Object each : node.methods) {
                MethodNode method = (MethodNode) each;
                if (method.name.equals("hasBookBox")) returnConstant(method, Opcodes.ICONST_0);
            }
        } else if (BOOKS.equals(transformedName)) {
            for (Object each : node.methods) {
                MethodNode method = (MethodNode) each;
                if (method.name.equals("throwIn") || method.name.equals("beforeTravel")) returnConstant(method, Opcodes.ICONST_0);
            }
        } else {
            // A jar for players has the game's obfuscated method names, the development game readable ones.
            boolean obfuscated = false;
            for (Iterator<?> it = node.methods.iterator(); it.hasNext(); ) {
                MethodNode method = (MethodNode) it.next();
                if (method.name.startsWith("func_")) obfuscated = true;
                if (PERMISSION.contains(method.name)) it.remove();
            }
            // The game's own check then asks the sender for this level.
            MethodNode level = new MethodNode(Opcodes.ACC_PUBLIC, obfuscated ? "func_82362_a" : "getRequiredPermissionLevel", "()I", null, null);
            returnConstant(level, Opcodes.ICONST_2);
            node.methods.add(level);
        }
        ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);
        node.accept(writer);
        return writer.toByteArray();
    }

    /** Makes the method only return a constant int, which is also how the JVM returns a boolean. */
    private static void returnConstant(MethodNode method, int constant) {
        method.instructions.clear();
        method.tryCatchBlocks.clear();
        method.localVariables = null;
        method.instructions.add(new InsnNode(constant));
        method.instructions.add(new InsnNode(Opcodes.IRETURN));
    }
}
