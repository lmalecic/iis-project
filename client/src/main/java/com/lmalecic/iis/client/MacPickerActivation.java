package com.lmalecic.iis.client;

import com.sun.jna.Callback;
import com.sun.jna.Function;
import com.sun.jna.NativeLibrary;
import com.sun.jna.Pointer;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;

/** Lets FileKit's AppKit panel receive focus without adding a Java Dock icon. */
public final class MacPickerActivation {
    private static final long ACCESSORY = 1L;

    private MacPickerActivation() {}

    public interface DispatchFunction extends Callback {
        void invoke(Pointer context);
    }

    public static void enable() throws InterruptedException, ExecutionException {
        if (!System.getProperty("os.name").startsWith("Mac")) {
            return;
        }

        var system = NativeLibrary.getInstance("System");
        var configure = new FutureTask<Void>(() -> {
            NativeLibrary.getInstance("/System/Library/Frameworks/AppKit.framework/AppKit");
            var objc = NativeLibrary.getInstance("objc");
            var message = objc.getFunction("objc_msgSend");
            var selector = objc.getFunction("sel_registerName");
            var appClass = objc.getFunction("objc_getClass").invokePointer(new Object[]{"NSApplication"});
            var app = message.invokePointer(new Object[]{appClass, selector(selector, "sharedApplication")});
            var changed = (Byte) message.invoke(byte.class,
                new Object[]{app, selector(selector, "setActivationPolicy:"), ACCESSORY});
            if (changed == 0) {
                throw new IllegalStateException("AppKit declined accessory activation policy");
            }
            return null;
        });

        if (system.getFunction("pthread_main_np").invokeInt(new Object[0]) != 0) {
            configure.run();
        } else {
            // dispatch_get_main_queue() is inline in Apple's headers.
            var mainQueue = system.getGlobalVariableAddress("_dispatch_main_q");
            DispatchFunction work = ignored -> configure.run();
            system.getFunction("dispatch_sync_f").invokeVoid(new Object[]{mainQueue, null, work});
        }
        configure.get();
    }

    private static Pointer selector(Function register, String name) {
        return register.invokePointer(new Object[]{name});
    }
}
