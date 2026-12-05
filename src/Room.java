import java.util.*;

public class Room {

    // Odanın benzersiz ID'si
    private String id;
    // Odanın adı
    private String name;
    // Odanın açıklaması
    private String description;

    // Yönler ve bağlı odalar (north, south, east, west)
    private Map<String, Room> exits = new HashMap<>();
    // Çıkışların kilitli olup olmadığını tutar
    private Map<String, Boolean> lockedExits = new HashMap<>();
    // Çıkış kapılarının isimlerini tutar
    private Map<String, String> doorNames = new HashMap<>();

    // Odadaki eşyalar
    private List<Item> items = new ArrayList<>();
    // Odadaki NPC'ler
    private List<NPC> npcs = new ArrayList<>();

    // Room nesnesi oluşturulurken ID, ad ve açıklama atanır
    public Room(String id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
    }

    // Bu oda ile başka bir oda arasında yön bağlantısı kurar
    public void connect(String direction, Room targetRoom) {
        direction = direction.toLowerCase();
        exits.put(direction, targetRoom);
        lockedExits.putIfAbsent(direction, false); // varsayılan kilit durumu false
    }

    // Odanın adını döndürür
    public String getName() {
        return name;
    }

    // Belirtilen yöndeki çıkışı döndürür
    public Room getExit(String direction) {
        return exits.get(direction.toLowerCase());
    }

    // Belirtilen yönü kilitler
    public void lockExit(String direction) {
        lockedExits.put(direction.toLowerCase(), true);
    }

    // Belirtilen yönün kilidini açar
    public void unlockExit(String direction) {
        lockedExits.put(direction.toLowerCase(), false);
    }

    // Belirtilen yön kilitli mi kontrol eder
    public boolean isLocked(String direction) {
        Boolean result = lockedExits.get(direction.toLowerCase());
        return result != null && result;
    }

    // Kapının adını belirler
    public void setDoorName(String direction, String doorName) {
        doorNames.put(direction.toLowerCase(), doorName);
    }

    // Kapının adını döndürür, yoksa "Kapı" döner
    public String getDoorName(String direction) {
        return doorNames.getOrDefault(direction.toLowerCase(), "Kapı");
    }

    // Odaya eşya ekler
    public void addItem(Item item) { items.add(item); }
    // Odadan eşya çıkarır
    public void removeItem(Item item) { items.remove(item); }
    // Odadaki eşyaları döndürür
    public List<Item> getItems() { return items; }

    // Odaya NPC ekler
    public void addNPC(NPC npc) { npcs.add(npc); }
    // İsme göre NPC döndürür, yoksa null döner
    public NPC getNPC(String name) {
        for (NPC npc : npcs) {
            if (npc.getName().equalsIgnoreCase(name)) return npc;
        }
        return null;
    }

    // Odadaki durumu ekrana yazdırır: açıklama, eşyalar, NPC'ler ve çıkışlar
    public void describe() {
        System.out.println("Şu anda bulunduğun yer: " + name);
        System.out.println(description);

        if (!exits.isEmpty()) {
            System.out.print("Çıkışlar: ");
            boolean first = true;
            for (String d : exits.keySet()) {
                if (!first) System.out.print(", ");
                System.out.print(d);
                first = false;
            }
            System.out.println();
        }

        if (!items.isEmpty()) {
            System.out.print("Eşyalar: ");
            boolean first = true;
            for (Item item : items) {
                if (!first) System.out.print(", ");
                System.out.print(item.getName());
                first = false;
            }
            System.out.println();
        }

        if (!npcs.isEmpty()) {
            System.out.print("Karakterler: ");
            boolean first = true;
            for (NPC npc : npcs) {
                if (!first) System.out.print(", ");
                System.out.print(npc.getName());
                first = false;
            }
            System.out.println();
        }
        System.out.println();
    }
}
