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
        expect(Persona.text(3).contains("uyu lan"));
        expect(!Persona.text(6).contains("uyu lan"));
        System.out.println("PersonaFixtures OK");
    }
}
