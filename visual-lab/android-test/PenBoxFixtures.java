package com.white.anita;

import java.util.Arrays;

public final class PenBoxFixtures {
    static void is(int[] got,int... want){if(!Arrays.equals(got,want))throw new AssertionError(Arrays.toString(got)+" != "+Arrays.toString(want));}
    public static void main(String[] args){
        is(PenBox.box(100,200,400,500,1280,800,24),100,200,400,500,1280,800);
        is(PenBox.box(400,500,100,200,1280,800,24),100,200,400,500,1280,800); // dragged up and left
        is(PenBox.box(-50,-9,5000,5000,1280,800,24),0,0,1280,800,1280,800);  // past the edges
        if(PenBox.box(100,100,100,100,1280,800,24)!=null||PenBox.box(100,100,400,110,1280,800,24)!=null)throw new AssertionError("tiny box");
        is(PenBox.crop(new int[]{100,200,400,500,1280,800},1280,800),100,200,300,300);
        is(PenBox.crop(new int[]{100,200,400,500,1280,800},2560,1600),200,400,600,600);
        is(PenBox.crop(new int[]{1279,799,1280,800,1280,800},640,400),639,399,1,1);
        for(String pkg:new String[]{"com.akbank.android.apps.akbank_direkt","com.pozitron.iscep","com.ziraat.ziraatmobil","com.garanti.cepsubesi","com.ykb.android",
            "com.vakifbank.mobile","com.mobillium.papara","com.google.android.apps.walletnfcrel","com.google.android.apps.authenticator2","com.x8bit.bitwarden",
            "tr.gov.turkiye.edevlet.kapisi","com.google.android.permissioncontroller"})
            if(!PenBox.blocked(pkg))throw new AssertionError("open: "+pkg);
        for(String pkg:new String[]{"com.google.android.youtube","com.android.chrome","com.termux","com.instagram.android",""})
            if(PenBox.blocked(pkg))throw new AssertionError("blocked: "+pkg);
        System.out.println("PenBox fixtures passed.");
    }
}
