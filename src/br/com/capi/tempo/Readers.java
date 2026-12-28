package br.com.capi.tempo;
import java.util.*;
final class Readers {
    static final Map<String,String> picks=new LinkedHashMap<>();
    private static final Map<String,String> types=new HashMap<>();
    private static void add(String id,String name,String type){picks.put(id,name);types.put(id,type);}
    static {
        add("com.amazon.kindle","Kindle","Livros digitais");
        add("com.google.android.apps.books","Google Play Livros","Livros, EPUB e PDF");
        add("com.adobe.reader","Adobe Acrobat Reader","Leitor de PDF");
        add("com.foobnix.pdf.reader","Librera","Leitor de PDF");
        add("com.xodo.pdf.reader","Xodo","Leitor de PDF");
        add("com.kobobooks.android","Kobo","Livros digitais");
        add("org.readera","ReadEra","Livros, EPUB e PDF");
        add("com.flyersoft.moonreader","Moon+ Reader","Livros e EPUB");
        add("com.scribd.app.reader0","Everand","Livros digitais");
        add("com.audible.application","Audible","Audiolivros");
        add("com.storytel","Storytel","Audiolivros e livros");
        add("com.overdrive.mobile.android.libby","Libby","Livros e audiolivros");
        add("com.blinkslabs.blinkist.android","Blinkist","Resumos em texto e áudio");
    }
    /** Apps de escuta. Com áudio tocando dispensam o toque e seguem rendendo com a tela apagada. */
    private static final Set<String> listening=new HashSet<>(Arrays.asList(
        "com.audible.application","com.storytel","com.overdrive.mobile.android.libby","com.blinkslabs.blinkist.android"));
    static boolean audio(String app){return listening.contains(app);}
    /**
     * Trecho do nome da tela de leitura de cada leitor, como o Android informa nos dados de uso.
     * Biblioteca, loja e ajustes usam outras telas. Leitor fora desta lista pontua em qualquer tela.
     */
    private static final Map<String,String> pages=new HashMap<>();
    static {
        pages.put("com.amazon.kindle","BookReaderActivity");
        pages.put("com.google.android.apps.books","ReadingActivity");
        pages.put("com.adobe.reader","ViewerActivity");
        pages.put("org.readera","ReadActivity");
    }
    static boolean known(String app){return pages.containsKey(app);}
    static boolean page(String app,String cls){
        String mark=pages.get(app);
        return mark!=null&&cls!=null&&cls.substring(cls.lastIndexOf('.')+1).contains(mark);
    }
    static String type(String app){
        String type=types.get(app);return type==null?"Leitor de PDF":type;
    }
    static String name(String id,String fallback){return picks.getOrDefault(id,fallback);}
}
