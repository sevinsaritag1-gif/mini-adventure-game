public abstract class Item {

    // Eşyanın benzersiz ID'si
    protected String id;
    // Eşyanın adı
    protected String name;
    // Eşyanın açıklaması
    protected String description;

    // Item oluşturulurken ID, isim ve açıklama atanır
    public Item(String id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
    }

    // Eşyanın ID'sini döndürür
    public String getId() { return id; }
    // Eşyanın adını döndürür
    public String getName() { return name; }
    // Eşyanın açıklamasını döndürür
    public String getDescription() { return description; }

    // Eşya kullanıldığında ne olacağını belirleyen abstract method
    public abstract void onUse(Player p, GameEngine ctx);

    // ----------------- ALT SINIFLAR -----------------

    // Anahtar eşyalar için sınıf
    public static class KeyItem extends Item {
        public KeyItem(String id, String name, String description) { super(id, name, description); }

        // Anahtar kullanıldığında, eğer doğu kapısı kilitliyse açılır ve oyuncu geçer
        @Override
        public void onUse(Player p, GameEngine ctx) {
            Room current = p.getCurrentRoom();
            if (current.isLocked("east")) {
                current.unlockExit("east");
                System.out.println("Kapının kilidini açtın ve doğuya, " +
                        current.getExit("east").getName() + "’a geçtin.");
                // Oyuncunun bulunduğu oda güncellenir
                p.setCurrentRoom(current.getExit("east"));
                p.getCurrentRoom().describe();
            } else {
                System.out.println("Bu anahtar burada bir işe yaramıyor.");
            }
        }
    }

    // Can artıran iksirler için sınıf
    public static class PotionItem extends Item {
        private int healAmount = 20; // İksirin artırdığı HP miktarı
        public PotionItem(String id, String name, String description) { super(id, name, description); }

        // İksir kullanıldığında oyuncunun HP'si artırılır
        @Override
        public void onUse(Player p, GameEngine ctx) {
            int oldHp = p.getHp();
            p.setHp(oldHp + healAmount);
            System.out.println("İksiri içtin. HP " + oldHp + " → " + p.getHp());
        }
    }

    // Saldırı gücü artıran silahlar için sınıf
    public static class WeaponItem extends Item {
        private int bonusAttack = 10; // Silahın sağladığı ekstra saldırı gücü
        public WeaponItem(String id, String name, String description) { super(id, name, description); }

        // Silah kuşanıldığında oyuncunun saldırı gücü artırılır
        @Override
        public void onUse(Player p, GameEngine ctx) {
            int oldAtk = p.getAttackPower();
            p.setAttackPower(oldAtk + bonusAttack);
            System.out.println("Silahı kuşandın. Saldırı gücün " + oldAtk + " → " + p.getAttackPower());
        }
    }
}
