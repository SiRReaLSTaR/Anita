package com.white.anita;

/** Diagnostic only. Matches the two complete intent labels within a bounded window, no action. */
final class LocalCommandCrosscheck {
    private String local,cloud;
    private long localAt,cloudAt;
    Long local(String value,long now){
        if(value==null)return null;
        local=value;localAt=now;return compare();
    }
    Long cloud(String value,long now){
        if(value==null)return null;
        cloud=value;cloudAt=now;return compare();
    }
    private Long compare(){
        if(local==null||cloud==null)return null;
        if(Math.abs(cloudAt-localAt)>2000){if(cloudAt>localAt)local=null;else cloud=null;return null;}
        if(!local.equals(cloud)){local=null;cloud=null;return null;}
        long delta=cloudAt-localAt;clear();return delta;
    }
    void clear(){local=cloud=null;localAt=cloudAt=0;}
}