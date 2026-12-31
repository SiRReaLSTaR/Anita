package com.white.anita;
public final class NavigationCommandFixtures {
    private static int n;
    static void cmd(String phrase, NavigationCommand.Kind kind, String destination, NavigationCommand.Mode mode) {
        NavigationCommand c = NavigationCommand.parse(phrase);
        if(c==null || c.kind!=kind || !destination.equals(c.destination) || c.mode!=mode)
            throw new AssertionError("Unexpected command: "+phrase+" -> "+c);
        n++;
    }
    static void ignore(String phrase) {
        if(NavigationCommand.parse(phrase)!=null) throw new AssertionError("False trigger: "+phrase);
        n++;
    }
    public static void main(String[] args) {
        cmd("Anita, konumum",NavigationCommand.Kind.CURRENT,"",NavigationCommand.Mode.NONE);
        cmd("Şu an neredeyim?",NavigationCommand.Kind.CURRENT,"",NavigationCommand.Mode.NONE);
        cmd("GPS konumumu göster",NavigationCommand.Kind.CURRENT,"",NavigationCommand.Mode.NONE);
        cmd("Anita, haritada Mersin Forum AVM'yi göster.",NavigationCommand.Kind.MAP,"Mersin Forum AVM",NavigationCommand.Mode.NONE);
        cmd("Haritada Galata Kulesi göster",NavigationCommand.Kind.MAP,"Galata Kulesi",NavigationCommand.Mode.NONE);
        cmd("Mersin Forum'a yol tarifi",NavigationCommand.Kind.ROUTE,"Mersin Forum",NavigationCommand.Mode.NONE);
        cmd("Anita, Mersin Forum'a yaya yol tarifi",NavigationCommand.Kind.ROUTE,"Mersin Forum",NavigationCommand.Mode.FOOT);
        cmd("Mersin Forum'a yürüyerek nasıl giderim?",NavigationCommand.Kind.ROUTE,"Mersin Forum",NavigationCommand.Mode.FOOT);
        cmd("Araçla Mersin Forum'a yol tarifi",NavigationCommand.Kind.ROUTE,"Mersin Forum",NavigationCommand.Mode.CAR);
        cmd("Beni Anıtkabir'e götür",NavigationCommand.Kind.ROUTE,"Anıtkabir",NavigationCommand.Mode.NONE);
        cmd("Yol tarifi",NavigationCommand.Kind.DESTINATION_REQUIRED,"",NavigationCommand.Mode.NONE);
        cmd("Yaya rotası Mersin Forum",NavigationCommand.Kind.ROUTE,"Mersin Forum",NavigationCommand.Mode.FOOT);
        cmd("Araç rotası Mersin Forum",NavigationCommand.Kind.ROUTE,"Mersin Forum",NavigationCommand.Mode.CAR);
        cmd("Anita, Mersin Forum AVM nerede?",NavigationCommand.Kind.MAP,"Mersin Forum AVM",NavigationCommand.Mode.NONE);
        cmd("Mersin'in haritasını göster",NavigationCommand.Kind.MAP,"Mersin",NavigationCommand.Mode.NONE);
        ignore("Anita, telefonum nerede?");
        ignore("Bunun anlamı nerede?");
        ignore("Konum nedir?");
        ignore("GPS nasıl çalışır?");
        ignore("YouTube");
        ignore("konumumu paylaş");
        ignore("Haritada gösterdiğin yer çok güzel");
        ignore("Beni Anıtkabir'e götürme");
        ignore("Yol tarifi uygulaması nasıl geliştirilir?");
        ignore("Konumumu gösterme");
        ignore("Yol tarifi nedir?");
        ignore("Anita, Mersin Forum'a nasıl giderim diye sordum");
        ignore("Bana yol tarifi yapma");
        String route=NavigationCommand.parse("Mersin Forum'a yaya yol tarifi").mapsUrl();
        if(!route.equals("https://www.google.com/maps/dir/?api=1&destination=Mersin%20Forum&travelmode=walking"))
            throw new AssertionError(route);
        n++;
        String uri=NavigationCommand.parse("Haritada A & B göster").mapsUrl();
        if(!uri.endsWith("query=A%20%26%20B"))throw new AssertionError(uri);n++;
        if(!"https://www.google.com/maps/@?api=1&map_action=map".equals(NavigationCommand.parse("konumum").mapsUrl()))throw new AssertionError("Current location must launch Maps directly");n++;
        if(!"https://www.google.com/maps/dir/?api=1".equals(NavigationCommand.parse("yol tarifi").mapsUrl()))throw new AssertionError("No destination must launch Maps directions form");n++;
        if(!"https://www.google.com/maps/dir/?api=1&destination=Mersin%20Forum&travelmode=driving".equals(NavigationCommand.parse("Araçla Mersin Forum'a yol tarifi").mapsUrl()))throw new AssertionError("Driving directions");n++;
        cmd("Harita",NavigationCommand.Kind.CURRENT,"",NavigationCommand.Mode.NONE);
        cmd("Anita, Google Haritalar",NavigationCommand.Kind.CURRENT,"",NavigationCommand.Mode.NONE);
        ignore("Google Haritalar hakkında bilgi ver");
        if(!NavigationCommand.alternateDestination("Mersin Forumuna").equals("Mersin Forum"))throw new AssertionError("suffix fallback");n++;
        System.out.println(n+" navigation command fixtures passed");
    }
}
