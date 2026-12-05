public class App {
    public static void main(String[] args) {
        // GameEngine sınıfından bir nesne oluşturuyoruz
        GameEngine engine = new GameEngine();

        // Oyunu başlatıyoruz
        // Bu metod, dünyayı oluşturur, oyuncuyu yerleştirir ve oyun döngüsünü başlatır
        engine.start();
    }
}
