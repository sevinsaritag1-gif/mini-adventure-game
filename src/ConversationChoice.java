public class ConversationChoice {

    // Bu seçimde gösterilecek metin
    private String text;

    // Bu seçimin ardından gidilecek diyalog düğümü
    private ConversationNode nextNode;

    // Constructor: seçim metni ve sonraki düğüm atanır
    public ConversationChoice(String text, ConversationNode nextNode) {
        this.text = text;
        this.nextNode = nextNode;
    }

    // Seçim metnini döndürür
    public String getText() { return text; }

    // Bu seçimi seçtiğinde geçilecek düğümü döndürür
    public ConversationNode getNextNode() { return nextNode; }
}
