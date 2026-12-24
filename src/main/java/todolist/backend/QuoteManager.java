package todolist.backend;

import java.util.ArrayList;
import java.util.Random;

public class QuoteManager {
    private ArrayList<String> quotes;
    private Random random;

    public QuoteManager() {
        quotes = new ArrayList<>();
        random = new Random();
        initializeQuotes();
    }

    private void initializeQuotes() {
        quotes.add("The only way to do great work is to love what you do. - Steve Jobs");
        quotes.add("Done is better than perfect. - Sheryl Sandberg");
        quotes.add("The secret of getting ahead is getting started. - Mark Twain");
        quotes.add("It always seems impossible until it's done. - Nelson Mandela");
        quotes.add("Small progress is still progress.");
        quotes.add("Focus on progress, not perfection.");
        quotes.add("You don't have to be great to start, but you have to start to be great.");
        quotes.add("The journey of a thousand miles begins with one step. - Lao Tzu");
        quotes.add("Don't wait for the perfect moment, take the moment and make it perfect.");
        quotes.add("Success is not final, failure is not fatal. - Winston Churchill");
    }

    public String getRandomQuote() {
        return quotes.get(random.nextInt(quotes.size()));
    }
} 