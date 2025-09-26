package com.qlc.general.enums;

public enum LocationStatus {

    AT_SOURCE_LOCATION(0),
    AT_SOURCE_PACKET_SHOP(10),

//    IN_TRANSIT_TO_SOURCE_GOVERNORATE_HUB(20),
    AT_SOURCE_GOVERNORATE_HUB(25),


//    IN_TRANSIT_TO_SOURCE_MAIN_HUB(35),
    AT_SOURCE_MAIN_HUB(40),


//    IN_TRANSIT_TO_DEST_MAIN_HUB(50),
    AT_DEST_MAIN_HUB(60),


//    IN_TRANSIT_TO_DEST_GOVERNORATE_HUB(70),
    AT_DEST_GOVERNORATE_HUB(75),

//    IN_TRANSIT_TO_DEST_PACKET_SHOP(80),
    AT_DEST_PACKET_SHOP(90),


//    IN_TRANSIT_TO_FINAL_DESTINATION(95),
    FINAL_DESTINATION(100);

    private final int progress;

    LocationStatus(int progress) {
        this.progress = progress;
    }

    public int getProgress() {
        return progress;
    }
}
