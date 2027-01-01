package com.white.anita;

final class PersonaFixtures {
    private static void expect(boolean ok){if(!ok)throw new AssertionError();}
    public static void main(String[] args){
        expect(Persona.polite("Kibar ol."));
        expect(Persona.polite("Anita, biraz KİBAR OL lütfen"));
        expect(Persona.polite("kibar ol amk"));
        expect(!Persona.polite("Kibar ol diye mail yaz"));
        expect(!Persona.polite("kibar olma"));
        expect(!Persona.polite(null));
        expect(Persona.polite("Anita, daha nazik konuşur musun lütfen?"));
        expect(Persona.polite("Kibar moda dön"));
        expect(Persona.polite("Küfrü bırakır mısın?"));
        expect(Persona.polite("Karaktersiz modu kapat"));
        expect(!Persona.polite("Küfür etme diye ona söyledim"));
        expect(!Persona.polite("Kibar moda dönme"));
        expect(!Persona.polite("Karaktersiz modu kapat yaz ekrana"));
        expect(!Persona.polite("Kibar olur musun dedi"));
        expect(Persona.text(3).contains("uyu lan"));
        expect(!Persona.text(6).contains("uyu lan"));
        String prompt = Persona.text(6);
        expect(prompt.contains("Tony Stark"));
        expect(prompt.contains("egoist"));
        expect(prompt.contains("ukala"));
        expect(prompt.contains("itiraz"));
        expect(prompt.contains("hatanı kabul"));
        String marker = "aynen tekrarlama: ";
        int start = prompt.indexOf(marker);
        expect(start >= 0);
        String[] phrases = prompt.substring(start + marker.length(), prompt.length() - 1).split(", | \\| ");
        expect(phrases.length == 100);
        expect(new java.util.HashSet<>(java.util.Arrays.asList(phrases)).size() == 100);
        System.out.println("PersonaFixtures OK");
    }
}
