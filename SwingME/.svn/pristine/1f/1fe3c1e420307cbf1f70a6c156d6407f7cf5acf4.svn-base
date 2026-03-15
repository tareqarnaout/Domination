package net.yura.ios;

import org.moe.natj.c.CRuntime;
import org.moe.natj.c.ann.CFunction;
import org.moe.natj.general.NatJ;
import org.moe.natj.general.ann.Runtime;
import org.moe.natj.general.ptr.BytePtr;
import org.moe.natj.general.ptr.NUIntPtr;
import org.moe.natj.general.ptr.VoidPtr;
import org.moe.natj.general.ptr.impl.PtrFactory;

@Runtime(CRuntime.class)
public class HWMachine {
    static {
        NatJ.register();
    }

    @CFunction
    public static native int sysctlbyname(BytePtr name, VoidPtr oldp, NUIntPtr oldlenp, VoidPtr newp, long newlen);

    public static String getMachineString() {
        String name = "hw.machine";
        byte[] tmp = new byte[name.getBytes().length + 1];
        System.arraycopy(name.getBytes(), 0, tmp, 0, name.getBytes().length);
        tmp[name.getBytes().length] = 0x0;
        BytePtr namePtr = PtrFactory.newByteArray(tmp);
        NUIntPtr sizePtr = PtrFactory.newNUIntReference(0);
        sysctlbyname(namePtr, null, sizePtr, null, 0);
        long longsize = sizePtr.get();
        BytePtr machinePtr = PtrFactory.newByteArray((int)longsize);
        sysctlbyname(namePtr, machinePtr, sizePtr, null, 0);
        return machinePtr.toUTF8String();
    }
}
