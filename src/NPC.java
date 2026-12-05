public abstract class NPC {

    // NPC'nin adı
    protected String name;

    // NPC oluşturulurken adı atanır
    public NPC(String name) { this.name = name; }

    // NPC'nin adını döndürür
    public String getName() { return name; }

    // NPC ile etkileşim methodu (alt sınıflarda implement edilir)
    public abstract void interact(Player p);

    // ----------------- ALT SINIFLAR -----------------

    // Dost NPC sınıfı
    public static class FriendlyNPC extends NPC {
        public FriendlyNPC(String name) { super(name); }

        // Dost NPC ile etkileşim, oyuncuya mesaj verir
        @Override
        public void interact(Player p) {
            System.out.println(name + ": \"Merhaba yolcu! Bu bölgede dikkatli ol.\"");
        }
    }

    // Düşman NPC sınıfı
    public static class EnemyNPC extends NPC {
        private int damage = 15; // Saldırının vereceği hasar miktarı

        public EnemyNPC(String name) { super(name); }

        // Düşman NPC saldırısı, oyuncunun HP'sini azaltır
        public void attack(Player p) {
            int oldHp = p.getHp();
            p.setHp(oldHp - damage);
            System.out.println(name + " sana saldırdı! HP " + oldHp + " → " + p.getHp());
        }

        // Etkileşim methodu, düşman NPC ile karşılaşınca saldırır
        @Override
        public void interact(Player p) { attack(p); }
    }
}
