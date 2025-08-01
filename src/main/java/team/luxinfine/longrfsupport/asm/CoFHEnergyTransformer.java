package team.luxinfine.longrfsupport.asm;

import ml.luxinfine.helper.utils.ASMUtils;
import ml.luxinfine.helper.utils.objects.ClassAccessor;
import ml.luxinfine.hooks.api.IASMTransformer;
import org.objectweb.asm.tree.*;

import java.lang.reflect.Modifier;

import static org.objectweb.asm.Opcodes.*;

@IASMTransformer.RawTransformer
public class CoFHEnergyTransformer implements IASMTransformer {

    @Override
    public TransformResult transform(String name, ClassNode clazz, ClassAccessor accessor) {
        //Интерфейсы не трогаем
        if (accessor.isInterface()) return TransformResult.PASS;

        boolean modified = false;
        modified |= transformEnergyContainer(clazz, accessor);
        modified |= transformEnergyProvider(clazz, accessor);
        modified |= transformEnergyReceiver(clazz, accessor);
        modified |= transformEnergyStorage(clazz, accessor);

        return modified ? TransformResult.SUCCESS : TransformResult.PASS;
    }

    private static boolean transformEnergyStorage(ClassNode clazz, ClassAccessor accessor) {
        if (!accessor.isInstanceOf("cofh.api.energy.IEnergyStorage") && checkImplementNoDepth(accessor, "team.luxinfine.longrfsupport.api.ILEnergyStorage")) {
            //Если класс реализует long-RF, но не реализует int-rf,
            //то внедряем фоллбек поддержку обычного int-rf API для других модов (обратная совместимость)

            createVirtualMethodIfAbsent(clazz,
                    "receiveEnergy", "(IZ)I",
                    new VarInsnNode(ALOAD, 0),
                    new VarInsnNode(ILOAD, 1),
                    new InsnNode(I2L),
                    new VarInsnNode(ILOAD, 2),
                    new MethodInsnNode(INVOKEVIRTUAL, clazz.name, "receiveLEnergy", "(JZ)J", false),
                    convertJ2IMethod(),
                    new InsnNode(IRETURN)
            );

            createVirtualMethodIfAbsent(clazz,
                    "extractEnergy", "(IZ)I",
                    new VarInsnNode(ALOAD, 0),
                    new VarInsnNode(ILOAD, 1),
                    new InsnNode(I2L),
                    new VarInsnNode(ILOAD, 2),
                    new MethodInsnNode(INVOKEVIRTUAL, clazz.name, "extractLEnergy", "(JZ)J", false),
                    convertJ2IMethod(),
                    new InsnNode(IRETURN)
            );

            createVirtualMethodIfAbsent(clazz,
                    "getEnergyStored", "()I",
                    new VarInsnNode(ALOAD, 0),
                    new MethodInsnNode(INVOKEVIRTUAL, clazz.name, "getLEnergyStored", "()J", false),
                    convertJ2IMethod(),
                    new InsnNode(IRETURN)
            );

            createVirtualMethodIfAbsent(clazz,
                    "getMaxEnergyStored", "()I",
                    new VarInsnNode(ALOAD, 0),
                    new MethodInsnNode(INVOKEVIRTUAL, clazz.name, "getMaxLEnergyStored", "()J", false),
                    convertJ2IMethod(),
                    new InsnNode(IRETURN)
            );

            clazz.interfaces.add("cofh/api/energy/IEnergyStorage");
            return true;
        } else if (!accessor.isInstanceOf("team.luxinfine.longrfsupport.api.ILEnergyStorage") && checkImplementNoDepth(accessor, "cofh.api.energy.IEnergyStorage")) {
            //Если же класс не реализовал интерфейс long-RF, но реализует обычный
            //API на уровне текущего же класса (чтобы не плодить патчи всех классов в иерархии),
            //То внедряем фоллбек имплементацию int-rf, чтобы "обычные" моды могли работать с объектами, реализующими long-rf

            createVirtualMethodIfAbsent(clazz,
                    "receiveLEnergy", "(JZ)J",
                    new VarInsnNode(ALOAD, 0),
                    new VarInsnNode(LLOAD, 1),
                    convertJ2IMethod(),
                    new VarInsnNode(ILOAD, 3),
                    new MethodInsnNode(INVOKEVIRTUAL, clazz.name, "receiveEnergy", "(IZ)I", false),
                    new InsnNode(I2L),
                    new InsnNode(LRETURN)
            );

            createVirtualMethodIfAbsent(clazz,
                    "extractLEnergy", "(JZ)J",
                    new VarInsnNode(ALOAD, 0),
                    new VarInsnNode(LLOAD, 1),
                    convertJ2IMethod(),
                    new VarInsnNode(ILOAD, 3),
                    new MethodInsnNode(INVOKEVIRTUAL, clazz.name, "extractEnergy", "(IZ)I", false),
                    new InsnNode(I2L),
                    new InsnNode(LRETURN)
            );

            createVirtualMethodIfAbsent(clazz,
                    "getLEnergyStored", "()J",
                    new VarInsnNode(ALOAD, 0),
                    new MethodInsnNode(INVOKEVIRTUAL, clazz.name, "getEnergyStored", "()I", false),
                    new InsnNode(I2L),
                    new InsnNode(LRETURN)
            );

            createVirtualMethodIfAbsent(clazz,
                    "getMaxLEnergyStored", "()J",
                    new VarInsnNode(ALOAD, 0),
                    new MethodInsnNode(INVOKEVIRTUAL, clazz.name, "getMaxEnergyStored", "()I", false),
                    new InsnNode(I2L),
                    new InsnNode(LRETURN)
            );

            clazz.interfaces.add("team/luxinfine/longrfsupport/api/ILEnergyStorage");
            return true;
        }

        return false;
    }

    private static boolean transformEnergyReceiver(ClassNode clazz, ClassAccessor accessor) {
        if (!accessor.isInstanceOf("cofh.api.energy.IEnergyReceiver") && checkImplementNoDepth(accessor, "team.luxinfine.longrfsupport.api.ILEnergyReceiver")) {
            //Если класс реализует long-RF, но не реализует int-rf,
            //то внедряем фоллбек поддержку обычного int-rf API для других модов (обратная совместимость)

            createVirtualMethodIfAbsent(clazz,
                    "receiveEnergy", "(Lnet/minecraftforge/common/util/ForgeDirection;IZ)I",
                    new VarInsnNode(ALOAD, 0),
                    new VarInsnNode(ALOAD, 1),
                    new VarInsnNode(ILOAD, 2),
                    new InsnNode(I2L),
                    new VarInsnNode(ILOAD, 3),
                    new MethodInsnNode(INVOKEVIRTUAL, clazz.name, "receiveLEnergy", "(Lnet/minecraftforge/common/util/ForgeDirection;JZ)J", false),
                    convertJ2IMethod(),
                    new InsnNode(IRETURN)
            );

            createVirtualMethodIfAbsent(clazz,
                    "getEnergyStored", "(Lnet/minecraftforge/common/util/ForgeDirection;)I",
                    new VarInsnNode(ALOAD, 0),
                    new VarInsnNode(ALOAD, 1),
                    new MethodInsnNode(INVOKEVIRTUAL, clazz.name, "getLEnergyStored", "(Lnet/minecraftforge/common/util/ForgeDirection;)J", false),
                    convertJ2IMethod(),
                    new InsnNode(IRETURN)
            );

            createVirtualMethodIfAbsent(clazz,
                    "getMaxEnergyStored", "(Lnet/minecraftforge/common/util/ForgeDirection;)I",
                    new VarInsnNode(ALOAD, 0),
                    new VarInsnNode(ALOAD, 1),
                    new MethodInsnNode(INVOKEVIRTUAL, clazz.name, "getMaxLEnergyStored", "(Lnet/minecraftforge/common/util/ForgeDirection;)J", false),
                    convertJ2IMethod(),
                    new InsnNode(IRETURN)
            );

            clazz.interfaces.add("cofh/api/energy/IEnergyReceiver");
            return true;
        } else if (!accessor.isInstanceOf("team.luxinfine.longrfsupport.api.ILEnergyReceiver") && checkImplementNoDepth(accessor, "cofh.api.energy.IEnergyReceiver")) {
            //Если же класс не реализовал интерфейс long-RF, но реализует обычный
            //API на уровне текущего же класса (чтобы не плодить патчи всех классов в иерархии),
            //То внедряем фоллбек имплементацию int-rf, чтобы "обычные" моды могли работать с объектами, реализующими long-rf

            createVirtualMethodIfAbsent(clazz,
                    "receiveLEnergy", "(Lnet/minecraftforge/common/util/ForgeDirection;JZ)J",
                    new VarInsnNode(ALOAD, 0),
                    new VarInsnNode(ALOAD, 1),
                    new VarInsnNode(LLOAD, 2),
                    convertJ2IMethod(),
                    new VarInsnNode(ILOAD, 4),
                    new MethodInsnNode(INVOKEVIRTUAL, clazz.name, "receiveEnergy", "(Lnet/minecraftforge/common/util/ForgeDirection;IZ)I", false),
                    new InsnNode(I2L),
                    new InsnNode(LRETURN)
            );

            createVirtualMethodIfAbsent(clazz,
                    "getLEnergyStored", "(Lnet/minecraftforge/common/util/ForgeDirection;)J",
                    new VarInsnNode(ALOAD, 0),
                    new VarInsnNode(ALOAD, 1),
                    new MethodInsnNode(INVOKEVIRTUAL, clazz.name, "getEnergyStored", "(Lnet/minecraftforge/common/util/ForgeDirection;)I", false),
                    new InsnNode(I2L),
                    new InsnNode(LRETURN)
            );

            createVirtualMethodIfAbsent(clazz,
                    "getMaxLEnergyStored", "(Lnet/minecraftforge/common/util/ForgeDirection;)J",
                    new VarInsnNode(ALOAD, 0),
                    new VarInsnNode(ALOAD, 1),
                    new MethodInsnNode(INVOKEVIRTUAL, clazz.name, "getMaxEnergyStored", "(Lnet/minecraftforge/common/util/ForgeDirection;)I", false),
                    new InsnNode(I2L),
                    new InsnNode(LRETURN)
            );

            clazz.interfaces.add("team/luxinfine/longrfsupport/api/ILEnergyReceiver");
            return true;
        }

        return false;
    }

    private static boolean transformEnergyProvider(ClassNode clazz, ClassAccessor accessor) {
        if (!accessor.isInstanceOf("cofh.api.energy.IEnergyProvider") && checkImplementNoDepth(accessor, "team.luxinfine.longrfsupport.api.ILEnergyProvider")) {
            //Если класс реализует long-RF, но не реализует int-rf,
            //то внедряем фоллбек поддержку обычного int-rf API для других модов (обратная совместимость)

            createVirtualMethodIfAbsent(clazz,
                    "extractEnergy", "(Lnet/minecraftforge/common/util/ForgeDirection;IZ)I",
                    new VarInsnNode(ALOAD, 0),
                    new VarInsnNode(ALOAD, 1),
                    new VarInsnNode(ILOAD, 2),
                    new InsnNode(I2L),
                    new VarInsnNode(ILOAD, 3),
                    new MethodInsnNode(INVOKEVIRTUAL, clazz.name, "extractLEnergy", "(Lnet/minecraftforge/common/util/ForgeDirection;JZ)J", false),
                    convertJ2IMethod(),
                    new InsnNode(IRETURN)
            );

            createVirtualMethodIfAbsent(clazz,
                    "getEnergyStored", "(Lnet/minecraftforge/common/util/ForgeDirection;)I",
                    new VarInsnNode(ALOAD, 0),
                    new VarInsnNode(ALOAD, 1),
                    new MethodInsnNode(INVOKEVIRTUAL, clazz.name, "getLEnergyStored", "(Lnet/minecraftforge/common/util/ForgeDirection;)J", false),
                    convertJ2IMethod(),
                    new InsnNode(IRETURN)
            );

            createVirtualMethodIfAbsent(clazz,
                    "getMaxEnergyStored", "(Lnet/minecraftforge/common/util/ForgeDirection;)I",
                    new VarInsnNode(ALOAD, 0),
                    new VarInsnNode(ALOAD, 1),
                    new MethodInsnNode(INVOKEVIRTUAL, clazz.name, "getMaxLEnergyStored", "(Lnet/minecraftforge/common/util/ForgeDirection;)J", false),
                    convertJ2IMethod(),
                    new InsnNode(IRETURN)
            );

            clazz.interfaces.add("cofh/api/energy/IEnergyProvider");
            return true;
        } else if (!accessor.isInstanceOf("team.luxinfine.longrfsupport.api.ILEnergyProvider") && checkImplementNoDepth(accessor, "cofh.api.energy.IEnergyProvider")) {
            //Если же класс не реализовал интерфейс long-RF, но реализует обычный
            //API на уровне текущего же класса (чтобы не плодить патчи всех классов в иерархии),
            //То внедряем фоллбек имплементацию int-rf, чтобы "обычные" моды могли работать с объектами, реализующими long-rf

            createVirtualMethodIfAbsent(clazz,
                    "extractLEnergy", "(Lnet/minecraftforge/common/util/ForgeDirection;JZ)J",
                    new VarInsnNode(ALOAD, 0),
                    new VarInsnNode(ALOAD, 1),
                    new VarInsnNode(LLOAD, 2),
                    convertJ2IMethod(),
                    new VarInsnNode(ILOAD, 4),
                    new MethodInsnNode(INVOKEVIRTUAL, clazz.name, "extractEnergy", "(Lnet/minecraftforge/common/util/ForgeDirection;IZ)I", false),
                    new InsnNode(I2L),
                    new InsnNode(LRETURN)
            );

            createVirtualMethodIfAbsent(clazz,
                    "getLEnergyStored", "(Lnet/minecraftforge/common/util/ForgeDirection;)J",
                    new VarInsnNode(ALOAD, 0),
                    new VarInsnNode(ALOAD, 1),
                    new MethodInsnNode(INVOKEVIRTUAL, clazz.name, "getEnergyStored", "(Lnet/minecraftforge/common/util/ForgeDirection;)I", false),
                    new InsnNode(I2L),
                    new InsnNode(LRETURN)
            );

            createVirtualMethodIfAbsent(clazz,
                    "getMaxLEnergyStored", "(Lnet/minecraftforge/common/util/ForgeDirection;)J",
                    new VarInsnNode(ALOAD, 0),
                    new VarInsnNode(ALOAD, 1),
                    new MethodInsnNode(INVOKEVIRTUAL, clazz.name, "getMaxEnergyStored", "(Lnet/minecraftforge/common/util/ForgeDirection;)I", false),
                    new InsnNode(I2L),
                    new InsnNode(LRETURN)
            );

            clazz.interfaces.add("team/luxinfine/longrfsupport/api/ILEnergyProvider");
            return true;
        }

        return false;
    }

    private static boolean transformEnergyContainer(ClassNode clazz, ClassAccessor accessor) {
        if (!accessor.isInstanceOf("cofh.api.energy.IEnergyContainerItem") && checkImplementNoDepth(accessor, "team.luxinfine.longrfsupport.api.ILEnergyContainerItem")) {
            //Если класс реализует long-RF, но не реализует int-rf,
            //то внедряем фоллбек поддержку обычного int-rf API для других модов (обратная совместимость)

            createVirtualMethodIfAbsent(clazz,
                    "receiveEnergy", "(Lnet/minecraft/item/ItemStack;IZ)I",
                    new VarInsnNode(ALOAD, 0),
                    new VarInsnNode(ALOAD, 1),
                    new VarInsnNode(ILOAD, 2),
                    new InsnNode(I2L),
                    new VarInsnNode(ILOAD, 3),
                    new MethodInsnNode(INVOKEVIRTUAL, clazz.name, "receiveLEnergy", "(Lnet/minecraft/item/ItemStack;JZ)J", false),
                    convertJ2IMethod(),
                    new InsnNode(IRETURN)
            );

            createVirtualMethodIfAbsent(clazz,
                    "extractEnergy", "(Lnet/minecraft/item/ItemStack;IZ)I",
                    new VarInsnNode(ALOAD, 0),
                    new VarInsnNode(ALOAD, 1),
                    new VarInsnNode(ILOAD, 2),
                    new InsnNode(I2L),
                    new VarInsnNode(ILOAD, 3),
                    new MethodInsnNode(INVOKEVIRTUAL, clazz.name, "extractLEnergy", "(Lnet/minecraft/item/ItemStack;JZ)J", false),
                    convertJ2IMethod(),
                    new InsnNode(IRETURN)
            );

            createVirtualMethodIfAbsent(clazz,
                    "getEnergyStored", "(Lnet/minecraft/item/ItemStack;)I",
                    new VarInsnNode(ALOAD, 0),
                    new VarInsnNode(ALOAD, 1),
                    new MethodInsnNode(INVOKEVIRTUAL, clazz.name, "getLEnergyStored", "(Lnet/minecraft/item/ItemStack;)J", false),
                    convertJ2IMethod(),
                    new InsnNode(IRETURN)
            );

            createVirtualMethodIfAbsent(clazz,
                    "getMaxEnergyStored", "(Lnet/minecraft/item/ItemStack;)I",
                    new VarInsnNode(ALOAD, 0),
                    new VarInsnNode(ALOAD, 1),
                    new MethodInsnNode(INVOKEVIRTUAL, clazz.name, "getMaxLEnergyStored", "(Lnet/minecraft/item/ItemStack;)J", false),
                    convertJ2IMethod(),
                    new InsnNode(IRETURN)
            );

            clazz.interfaces.add("cofh/api/energy/IEnergyContainerItem");
            return true;
        } else if (!accessor.isInstanceOf("team.luxinfine.longrfsupport.api.ILEnergyContainerItem") && checkImplementNoDepth(accessor, "cofh.api.energy.IEnergyContainerItem")) {
            //Если же класс не реализовал интерфейс long-RF, но реализует обычный
            //API на уровне текущего же класса (чтобы не плодить патчи всех классов в иерархии),
            //То внедряем фоллбек имплементацию int-rf, чтобы "обычные" моды могли работать с объектами, реализующими long-rf

            createVirtualMethodIfAbsent(clazz,
                    "receiveLEnergy", "(Lnet/minecraft/item/ItemStack;JZ)J",
                    new VarInsnNode(ALOAD, 0),
                    new VarInsnNode(ALOAD, 1),
                    new VarInsnNode(LLOAD, 2),
                    convertJ2IMethod(),
                    new VarInsnNode(ILOAD, 4),
                    new MethodInsnNode(INVOKEVIRTUAL, clazz.name, "receiveEnergy", "(Lnet/minecraft/item/ItemStack;IZ)I", false),
                    new InsnNode(I2L),
                    new InsnNode(LRETURN)
            );

            createVirtualMethodIfAbsent(clazz,
                    "extractLEnergy", "(Lnet/minecraft/item/ItemStack;JZ)J",
                    new VarInsnNode(ALOAD, 0),
                    new VarInsnNode(ALOAD, 1),
                    new VarInsnNode(LLOAD, 2),
                    convertJ2IMethod(),
                    new VarInsnNode(ILOAD, 4),
                    new MethodInsnNode(INVOKEVIRTUAL, clazz.name, "extractEnergy", "(Lnet/minecraft/item/ItemStack;IZ)I", false),
                    new InsnNode(I2L),
                    new InsnNode(LRETURN)
            );

            createVirtualMethodIfAbsent(clazz,
                    "getLEnergyStored", "(Lnet/minecraft/item/ItemStack;)J",
                    new VarInsnNode(ALOAD, 0),
                    new VarInsnNode(ALOAD, 1),
                    new MethodInsnNode(INVOKEVIRTUAL, clazz.name, "getEnergyStored", "(Lnet/minecraft/item/ItemStack;)I", false),
                    new InsnNode(I2L),
                    new InsnNode(LRETURN)
            );

            createVirtualMethodIfAbsent(clazz,
                    "getMaxLEnergyStored", "(Lnet/minecraft/item/ItemStack;)J",
                    new VarInsnNode(ALOAD, 0),
                    new VarInsnNode(ALOAD, 1),
                    new MethodInsnNode(INVOKEVIRTUAL, clazz.name, "getMaxEnergyStored", "(Lnet/minecraft/item/ItemStack;)I", false),
                    new InsnNode(I2L),
                    new InsnNode(LRETURN)
            );

            clazz.interfaces.add("team/luxinfine/longrfsupport/api/ILEnergyContainerItem");
            return true;
        }

        return false;
    }

    private static MethodInsnNode convertJ2IMethod() {
        return new MethodInsnNode(INVOKESTATIC, "team/luxinfine/longrfsupport/asm/ASMFactory", "__safeCastJI", "(J)I", false);
    }

    //Генерирует non-static метод с указанными инструкциями, если его не существует
    private static void createVirtualMethodIfAbsent(ClassNode clazz, String methodName, String methodDesc, AbstractInsnNode... instructions) {
        MethodNode method = ASMUtils.findMethod(clazz, methodName, methodDesc).orElse(null);
        if (method != null) {
            if ((method.access & ACC_PUBLIC) == 0 || (method.access & ACC_STATIC) != 0)
                throw new IllegalStateException("Cant generate method " + clazz.name + "#" + methodName + ": Method already exists, but invalid modifiers (" + Modifier.toString(method.access) + ")");
        } else {
            method = (MethodNode) clazz.visitMethod(ACC_PUBLIC, methodName, methodDesc, null, null);
            method.visitCode();
            method.instructions = ASMUtils.createList(instructions);
            method.visitEnd();
        }
    }

    //Проверяет реализован ли интерфейс БЕЗ обхода в глубину родителей (только учет глубины интерфейсов)
    private static boolean checkImplementNoDepth(ClassAccessor accessor, String interfaceName) {
        for (ClassAccessor i : accessor.getInterfaces()) {
            if (i.isInstanceOf(interfaceName)) {
                return true;
            }
        }
        return false;
    }
}
