package com.white.anita;

import java.util.Locale;
import java.util.regex.Pattern;

/** The pencil's arithmetic and its app blocklist. No Android here, so PenBoxFixtures can test it. */
final class PenBox {
    /** A drag as {left,top,right,bottom,screenWidth,screenHeight}, or null when it is too small to be meant. */
    static int[] box(float x1,float y1,float x2,float y2,int width,int height,int min){
        int left=clamp(Math.min(x1,x2),width),right=clamp(Math.max(x1,x2),width);
        int top=clamp(Math.min(y1,y2),height),bottom=clamp(Math.max(y1,y2),height);
        return right-left<min||bottom-top<min?null:new int[]{left,top,right,bottom,width,height};
    }
    private static int clamp(float v,int max){return Math.max(0,Math.min(max,Math.round(v)));}

    /** The box in a screenshot of another size, as {x,y,width,height} inside the image. */
    static int[] crop(int[] box,int imageWidth,int imageHeight){
        int x=Math.min(imageWidth-1,(int)((long)box[0]*imageWidth/box[4])),y=Math.min(imageHeight-1,(int)((long)box[1]*imageHeight/box[5]));
        int right=(int)((long)box[2]*imageWidth/box[4]),bottom=(int)((long)box[3]*imageHeight/box[5]);
        return new int[]{x,y,Math.max(1,Math.min(imageWidth,right)-x),Math.max(1,Math.min(imageHeight,bottom)-y)};
    }

    // shortcut: matched by package name only; an unlisted app, or a bank's site in a browser, is not recognised.
    private static final Pattern BLOCKED=Pattern.compile(
        "bank|wallet|cuzdan|papara|paypal|paycell|gpay|ininal|tosla|iscep|ziraat|yapikredi|\\.ykb|vakif|garanti|enpara|\\.qnb|kuveytturk|albaraka|"
        +"authenticator|password|bitwarden|lastpass|keepass|dashlane|proton\\.android\\.pass|coinbase|binance|btcturk|paribu|metamask|"
        +"edevlet|permissioncontroller|packageinstaller");
    /** Money, password, identity and permission apps: the pencil takes no picture there. */
    static boolean blocked(String pkg){return pkg!=null&&BLOCKED.matcher(pkg.toLowerCase(Locale.ROOT)).find();}
}
