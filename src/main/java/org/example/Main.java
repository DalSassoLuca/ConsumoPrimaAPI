package org.example;

import java.util.List;
import java.util.Scanner;

public class Main {
    private static final String[] ART = {
            "        _nnnn_", "       dGGGGMMb", "      @p~qp~~qMb", "      M|@||@) M|",
            "      @,----.JM|", "     JS^\\__/  qKL", "    dZP        qKRb", "   dZP          qKKb",
            "  fZP            SMMb", "  HZM            MMMM", "  FqM            MMMM", "__| \".        |\\dS\"qML",
            "|    `.       | `' \\Zq", "_)      \\.___.,|     .'", "\\____   )MMMMMP|   .'", "     `-'       `--'"
    };

    public static void main(String[] args) {
        API api = new API();
        try (PokemonDatabase database = new PokemonDatabase("database.db"); Scanner input = new Scanner(System.in)) {
            System.out.println("\n⚡ POKÉDEX DEL CAOS ⚡\nSQLite tiene fame: dagli dei Pokémon!\n");
            boolean running = true;
            while (running) {
                System.out.println("\n1) Aggiungi un Pokémon (dall'API)\n2) Rimuovi un Pokémon\n3) Stampa il database\n4) Cerca un Pokémon\n5) Esci (senza usare Fuggifugio)");
                switch (ask(input, "Scegli la tua mossa: ")) {
                    case "1" -> fetchAndOffer(input, api, database, ask(input, "Nome o ID: "));
                    case "2" -> remove(input, database);
                    case "3" -> printAll(input, database);
                    case "4" -> search(input, api, database);
                    case "5" -> { System.out.println("\n🏃 Hai usato FUGGITUTTO! La Pokédex ti aspetta. Ciao!\n"); running = false; }
                    default -> System.out.println("Mossa fallita! Scegli un numero da 1 a 5.");
                }
            }
        } catch (Exception e) {
            System.err.println("Team Rocket ha sabotato qualcosa: " + e.getMessage());
        }
    }

    private static void search(Scanner input, API api, PokemonDatabase db) {
        String query = ask(input, "Chi cerchiamo? Nome o ID: ");
        try {
            Pokemon p = db.find(query);
            if (p != null) {
                System.out.println("\n💾 Trovato nel database: (niente chiamata API!)");
                show(p);
                return;
            }
            System.out.println("\n🔎 Non è in archivio. Chiamo la PokéAPI...");
            fetchAndOffer(input, api, db, query);
        } catch (Exception e) { System.out.println("Ricerca fallita: " + e.getMessage()); }
    }

    private static void fetchAndOffer(Scanner input, API api, PokemonDatabase db, String query) {
        try {
            Pokemon p = api.getPokemonByName(query.trim().toLowerCase());
            show(p);
            if (ask(input, "Lo archiviamo nella Pokédex? (s/n): ").equalsIgnoreCase("s")) {
                db.save(p);
                System.out.println("✅ Salvato! Ora vive anche in database.db.");
            } else System.out.println("🫡 Niente cattura: è libero come un Pidgey.");
        } catch (Exception e) { System.out.println("Pokémon non trovato o API irraggiungibile: " + e.getMessage()); }
    }

    private static void remove(Scanner input, PokemonDatabase db) {
        String query = ask(input, "Nome o ID da rimuovere: ");
        try {
            if (db.delete(query)) System.out.println("🗑️ Rimosso! Il Pokémon ha cambiato regione.");
            else System.out.println("Qui non c'è nessuno. Hai controllato nell'erba alta?");
        } catch (Exception e) { System.out.println("Cancellazione fallita: " + e.getMessage()); }
    }

    private static void printAll(Scanner input, PokemonDatabase db) {
        try {
            String filter = ask(input, "Filtro tipo (invio = tutti, es. fire): ").trim();
            List<Pokemon> list = db.all(filter);
            if (list.isEmpty()) System.out.println("Pokédex vuota. Persino MissingNo è perplesso.");
            else { System.out.println("\n📚 " + list.size() + " Pokémon trovati:"); list.forEach(Main::show); }
        } catch (Exception e) { System.out.println("Lettura fallita: " + e.getMessage()); }
    }

    private static void show(Pokemon p) {
        System.out.println("\n" + ART[0]);
        for (int i = 1; i < ART.length; i++) System.out.println(ART[i]);
        System.out.println("✨ N. " + p.id() + " — " + capitalize(p.name()) + " ✨");
        System.out.println("Tipo: " + (p.types() == null || p.types().isEmpty() ? "misterioso" : String.join(" / ", p.types().stream().map(t -> t.type().name()).toList())));
        System.out.println("(Sprite ASCII d'emergenza: il terminale non ha bisogno di una palestra grafica.)");
    }

    private static String capitalize(String s) { return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1); }
    private static String ask(Scanner input, String prompt) { System.out.print(prompt); return input.nextLine().trim(); }
}
