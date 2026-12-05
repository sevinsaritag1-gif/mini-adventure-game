import java.util.ArrayList;
import java.util.List;

public class ConversationNode {

    // Bu düğümdeki diyalog metni
    private String text;

    // Bu düğümden sonraki seçenekler
    private List<ConversationChoice> choices = new ArrayList<>();

    // Düğüm oluşturulurken metin atanır
    public ConversationNode(String text) { this.text = text; }

    // Düğüme bir seçim ekler
    public void addChoice(ConversationChoice choice) { choices.add(choice); }

    // Diyaloğu ekrana yazdırır, seçenekleri numaralandırır
    public void show() {
        System.out.println(text);
        if (choices.isEmpty()) {
            System.out.println("(Seçenek yok)");
            return;
        }
        for (int i = 0; i < choices.size(); i++) {
            System.out.println((i + 1) + ") " + choices.get(i).getText());
        }
    }

    // Seçilen indeksteki seçimi döndürür, geçersiz ise null döner
    public ConversationChoice getChoice(int index) {
        if (index < 1 || index > choices.size()) return null;
        return choices.get(index - 1);
    }
}
