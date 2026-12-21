package com.white.anita;
final class FloatPosition {
    static int limit(int value,int room){return Math.max(0,Math.min(Math.max(0,room),value));}
    static float fraction(int value,int room){return room<=0?0f:(float)limit(value,room)/room;}
    static int offset(float ratio,int room){
        return limit(Math.round(ratio*Math.max(0,room)),room);
    }
}
