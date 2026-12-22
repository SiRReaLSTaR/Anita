package com.white.anita;
public final class FloatPositionFixtures {
    public static void main(String[] args){
        if(FloatPosition.limit(-15,100)!=0||FloatPosition.limit(140,100)!=100||
           FloatPosition.limit(10,-15)!=0||FloatPosition.fraction(10,0)!=0f||
           FloatPosition.offset(1.4f,100)!=100||FloatPosition.offset(-.5f,100)!=0)
            throw new AssertionError("Screen bounds");
        for(int width=0;width<=250;width++)for(int x=0;x<=width;x++){
            float saved=FloatPosition.fraction(x,width);
            if(FloatPosition.offset(saved,width)!=x)throw new AssertionError("Saved position");
            if(FloatPosition.offset(saved,width/2)>width/2)throw new AssertionError("Rotation");
        }
        System.out.println("Floating window position fixtures passed");
    }
}
