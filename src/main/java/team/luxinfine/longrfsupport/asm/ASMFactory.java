package team.luxinfine.longrfsupport.asm;

public class ASMFactory {

    //ASM used
    public static int __safeCastJI(long var) {
        if (var <= Integer.MIN_VALUE)
            return Integer.MIN_VALUE;
        if (var >= Integer.MAX_VALUE)
            return Integer.MAX_VALUE;
        return (int) var;
    }
}
