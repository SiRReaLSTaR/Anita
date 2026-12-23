package com.white.anita;
final class SearchTurnFixtures {
    static void expect(boolean yes){if(!yes)throw new AssertionError("Search fixture failed");}
    static SearchTurn filled(){
        SearchTurn t=new SearchTurn();
        t.query("dolar kuru");t.source("Akbank","https://example.com/a");t.suggestions("<div>öneri</div>");
        t.spoken("Dolar yaklaşık ");t.spoken("51 lira.");
        return t;
    }
    public static void main(String[] args){
        SearchTurn t=filled();
        t.source("Akbank","https://example.com/a");t.source("Düz","http://example.com/b");t.source("Betik","javascript:alert(1)");t.source("","https://example.com/c");
        SearchTurn.Result r=t.take();
        expect(r!=null&&"dolar kuru".equals(r.query)&&"Dolar yaklaşık 51 lira.".equals(r.text)&&"<div>öneri</div>".equals(r.html));
        expect(r.sources.size()==2&&"Akbank".equals(r.sources.get(0).title)&&"https://example.com/c".equals(r.sources.get(1).url));
        expect("Kaynak".equals(r.sources.get(1).title));
        expect(t.take()==null);

        // The card fills while the reply arrives: peek keeps the data and the turn number.
        t=filled();SearchTurn.Result first=t.peek();t.spoken(" Devamı.");SearchTurn.Result more=t.peek();
        expect(first.turn==more.turn&&more.text.endsWith("Devamı.")&&t.take().turn==first.turn);
        expect(t.peek()==null&&filled().peek()!=null);
        t.suggestions("<div/>");t.spoken("yeni");expect(t.peek().turn!=first.turn);
        t.suppress();expect(t.peek()==null);
        expect(filled().peek().turn!=filled().peek().turn);

        // No search suggestions or no transcript: no card.
        t=new SearchTurn();t.spoken("Merhaba");expect(t.take()==null);
        t=new SearchTurn();t.suggestions("<div/>");expect(t.take()==null);

        t=filled();t.clear();expect(t.take()==null);
        // A prompt card wins the turn, even if search data keeps arriving; the next turn is normal.
        t=filled();t.suppress();t.spoken("devam");expect(t.take()==null);
        t.suggestions("<div/>");t.spoken("yeni");expect("yeni".equals(t.take().text));

        // Prompt delivered after turnComplete must not swallow the next search.
        t=filled();t.take();t.suppress();t.suggestions("<div/>");t.spoken("sonraki");expect(t.take()!=null);

        t=filled();t.suggestions(new String(new char[100001]).replace('\0','x'));expect("<div>öneri</div>".equals(t.take().html));
        t=filled();t.spoken(new String(new char[24001]).replace('\0','x'));expect(t.take()==null);
        t=filled();for(int i=0;i<9;i++)t.source("s"+i,"https://example.com/"+i);expect(t.take().sources.size()==5);
    }
}
