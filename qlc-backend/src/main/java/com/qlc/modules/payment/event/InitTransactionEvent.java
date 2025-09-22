package com.qlc.modules.payment.event;

import com.qlc.modules.packet.model.PackageEntity;
import org.springframework.context.ApplicationEvent;

public class InitTransactionEvent extends ApplicationEvent {
    private PackageEntity pkg;


    public InitTransactionEvent(Object source, PackageEntity pkg) {
        super(source);
        this.pkg = pkg;
    }

    public PackageEntity getPkg() {
        return pkg;
    }
}
