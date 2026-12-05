import java.util.*;
import java.util.function.Consumer;

public class GameEngine {

    // Oyuncu nesnesi
    private Player player;

    // Kullanıcıdan girdi almak için Scanner
    private Scanner scanner = new Scanner(System.in);

    // Oyun dünyasındaki odalar
    private Room salon, silahOdasi, koridor;

    // Mevcut diyalog düğümü
    private ConversationNode currentConversation = null;

    // Komutların saklandığı harita, her komut bir Consumer ile çalıştırılır
    private Map<String, Consumer<String[]>> commands = new HashMap<>();

    // Oyun başlatılır
    public void start() {
        createWorld();   // Oyun dünyası oluşturulur
        setupCommands(); // Komutlar yapılandırılır
        System.out.println("=== Mini Macera ===");
        player.getCurrentRoom().describe(); // Oyuncunun bulunduğu oda açıklanır
        gameLoop(); // Oyun döngüsü başlatılır
    }

    // Oyun dünyasını oluşturur ve odaları, eşyaları ve NPC'leri ekler
    private void createWorld() {
        player = new Player();

        // Odaları oluştur
        salon = new Room("salon", "Salon", "Geniş, hafif loş bir salon.");
        silahOdasi = new Room("silah", "Silah Odası", "Duvarlarda silahlar asılı.");
        koridor = new Room("koridor", "Koridor", "Dar ve uzun bir koridor.");

        // Odaları bağlall
        salon.connect("east", silahOdasi);
        salon.connect("south", koridor);
        silahOdasi.connect("west", salon);
        koridor.connect("north", salon);

        // Kapıları kilitle ve isimlendir
        salon.setDoorName("east", "Kırmızı kapı");
        salon.lockExit("east");

        // Eşyaları ekle
        Item redKey = new Item.KeyItem("key_red", "kırmızı_anahtar", "Kırmızı bir anahtar.");
        salon.addItem(redKey);

        Item sword = new Item.WeaponItem("sword_01", "Demir Kılıç", "Güçlü bir demir kılıç.");
        Item potion = new Item.PotionItem("potion_01", "Can İksiri", "HP’ni 20 artırır.");
        silahOdasi.addItem(sword);
        silahOdasi.addItem(potion);

        // NPC ekle
        NPC muhafiz = new NPC.FriendlyNPC("Muhafız");
        salon.addNPC(muhafiz);

        // Oyuncuyu başlangıç odasına yerleştir
        player.setCurrentRoom(salon);
    }

    // Komutları yapılandırır ve hangi komut hangi işlemi yapacak belirler
    private void setupCommands() {
        commands.put("look", args -> player.getCurrentRoom().describe());
        commands.put("go", args -> {
            if (args.length < 2) System.out.println("Kullanım: go <yön>");
            else safeExecute(() -> player.move(args[1]));
        });
        commands.put("take", args -> {
            if (args.length < 2) System.out.println("Kullanım: take <eşya_id>");
            else safeExecute(() -> player.take(args[1]));
        });
        commands.put("use", args -> {
            if (args.length < 2) System.out.println("Kullanım: use <eşya_id>");
            else safeExecute(() -> player.use(args[1], this));
        });
        commands.put("talk", args -> {
            if (args.length < 2) System.out.println("Kullanım: talk <npc_adı>");
            else safeExecute(() -> talkToNPC(args[1]));
        });
        commands.put("say", args -> {
            if (args.length < 2) System.out.println("Kullanım: say <seçenek_numarası>");
            else safeExecute(() -> continueConversation(args[1]));
        });
        commands.put("inv", args -> player.inventoryText());
        commands.put("help", args -> printHelp());
        commands.put("quit", args -> {
            System.out.println("Oyun sonlandırıldı.");
            System.exit(0);
        });
    }

    // Ana oyun döngüsü, kullanıcıdan sürekli komut alır
    private void gameLoop() {
        while (true) {
            System.out.print("> ");
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) processCommand(input);
        }
    }

    // Kullanıcının girdiği komutu işler
    private void processCommand(String input) {
        String[] parts = input.split("\\s+"); // Komutu parçalar
        String cmd = parts[0].toLowerCase();  // Komutu küçük harfe çevir
        Consumer<String[]> action = commands.get(cmd); // Komutu bul
        if (action != null) {
            action.accept(parts); // Komutu çalıştır
        } else {
            System.out.println("Bilinmeyen komut."); // Tanınmayan komut
        }
    }

    // Güvenli şekilde işlem çalıştırır, NullPointer ve diğer hataları yakalar
    private void safeExecute(Runnable action) {
        try {
            action.run();
        } catch (NullPointerException e) {
            System.out.println("Bir sistem hatası oluştu (NullPointerException). İşleme devam ediliyor.");
        } catch (Exception e) {
            System.out.println("Beklenmeyen bir hata oluştu: " + e.getMessage());
        }
    }

    // NPC ile etkileşime girer
    private void talkToNPC(String npcName) {
        NPC npc = player.getCurrentRoom().getNPC(npcName);
        if (npc == null) {
            System.out.println("Burada böyle bir karakter yok.");
            return;
        }
        npc.interact(player);
        if (npc instanceof NPC.FriendlyNPC && npc.getName().equalsIgnoreCase("Muhafız")) {
            createConversation_Muhafiz(); // Muhafız ile özel diyalog başlat
        }
        if (currentConversation != null) currentConversation.show();
    }

    // Diyalogta seçimi devam ettirir
    private void continueConversation(String choiceIndexStr) {
        if (currentConversation == null) {
            System.out.println("Şu anda bir diyalog içinde değilsin.");
            return;
        }
        int index;
        try { index = Integer.parseInt(choiceIndexStr); }
        catch (NumberFormatException e) {
            System.out.println("Geçerli bir sayı gir.");
            return;
        }
        ConversationChoice choice = currentConversation.getChoice(index);
        if (choice == null) {
            System.out.println("Geçersiz seçim.");
            return;
        }
        currentConversation = choice.getNextNode();
        if (currentConversation == null) System.out.println("Diyalog sona erdi.");
        else currentConversation.show();
    }

    // Muhafız NPC ile özel diyalog oluşturur
    private void createConversation_Muhafiz() {
        ConversationNode n1 = new ConversationNode("Muhafız: \"Bu bölge tehlikeli, dikkatli ol!\"");
        ConversationNode n2 = new ConversationNode("Muhafız: \"Kırmızı anahtarı bulursan doğu kapısını açabilirsin.\"");
        ConversationNode n3 = new ConversationNode("Muhafız: \"O halde yolun açık olsun.\"");

        n1.addChoice(new ConversationChoice("Neden tehlikeli?", n2));
        n1.addChoice(new ConversationChoice("Tamam, teşekkürler.", n3));

        currentConversation = n1;
    }

    // Yardım menüsünü ekrana yazdırır
    private void printHelp() {
        System.out.println("Komutlar:");
        System.out.println("look            - Bulunduğun odayı incele");
        System.out.println("go <yön>        - Belirtilen yöne git (north, south, east, west)");
        System.out.println("take <id>       - Eşya al");
        System.out.println("use <id>        - Eşya kullan");
        System.out.println("talk <npc>      - NPC ile konuş");
        System.out.println("say <numara>    - Diyalog seçimi yap");
        System.out.println("inv             - Envanteri göster");
        System.out.println("help            - Yardım menüsü");
        System.out.println("quit            - Oyundan çık");
    }
}
