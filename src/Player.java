import java.util.ArrayList;
import java.util.List;

public class Player {

    // Oyuncunun şu an bulunduğu oda
    private Room currentRoom;

    // Oyuncunun sahip olduğu eşyaların listesi
    private List<Item> inventory = new ArrayList<>();

    // Oyuncunun can puanı (HP)
    private int hp = 100;

    // Oyuncunun saldırı gücü
    private int attackPower = 5;

    // Mevcut odayı döndürür
    public Room getCurrentRoom() { return currentRoom; }

    // Mevcut odayı ayarlar
    public void setCurrentRoom(Room currentRoom) { this.currentRoom = currentRoom; }

    // HP değerini döndürür
    public int getHp() { return hp; }

    // HP değerini ayarlar
    public void setHp(int hp) { this.hp = hp; }

    // Saldırı gücünü döndürür
    public int getAttackPower() { return attackPower; }

    // Saldırı gücünü ayarlar
    public void setAttackPower(int attackPower) { this.attackPower = attackPower; }

    // Oyuncuyu belirtilen yöne hareket ettirir
    public void move(String direction) {
        Room next = currentRoom.getExit(direction);
        if (next == null) { // Eğer çıkış yoksa uyarı göster
            System.out.println("Bu yönde çıkış yok.");
            return;
        }
        if (currentRoom.isLocked(direction)) { // Eğer kapı kilitliyse uyarı göster
            System.out.println(currentRoom.getDoorName(direction) + " kilitli.");
            return;
        }
        currentRoom = next; // Oyuncuyu yeni odaya taşır
        currentRoom.describe(); // Yeni odanın bilgilerini gösterir
    }

    // Odadaki bir eşyayı alır
    public void take(String itemIdOrName) {
        Item found = null;
        for (Item i : currentRoom.getItems()) {
            if (i.getId().equalsIgnoreCase(itemIdOrName) || i.getName().equalsIgnoreCase(itemIdOrName)) {
                found = i;
                break;
            }
        }
        if (found == null) { // Eşya bulunamazsa hata mesajı
            System.out.println("Böyle bir eşya/karakter bulunmuyor.");
            return;
        }

        currentRoom.removeItem(found); // Eşyayı odadan çıkarır
        inventory.add(found); // Eşyayı oyuncunun envanterine ekler
        System.out.println(found.getName() + " alındı.");
    }

    // Envanterdeki bir eşyayı kullanır
    public void use(String itemIdOrName, GameEngine ctx) {
        Item found = null;
        for (Item i : inventory) {
            if (i.getId().equalsIgnoreCase(itemIdOrName) || i.getName().equalsIgnoreCase(itemIdOrName)) {
                found = i;
                break;
            }
        }
        if (found == null) { // Eşya envanterde yoksa hata mesajı
            System.out.println("Bu eşya sende yok.");
            return;
        }

        found.onUse(this, ctx); // Eşyayı kullanır
    }

    // Envanterdeki tüm eşyaları ekrana yazdırır
    public void inventoryText() {
        System.out.println("--- Envanter ---");
        if (inventory.isEmpty()) { // Eğer envanter boşsa mesaj göster
            System.out.println("Envanter boş.");
            return;
        }
        for (Item i : inventory) System.out.println("- " + i.getId() + " (" + i.getName() + ")");
    }
}
