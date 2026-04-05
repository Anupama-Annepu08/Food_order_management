package com.saveur.foodorder.config;

import com.saveur.foodorder.model.MenuItem;
import com.saveur.foodorder.model.User;
import com.saveur.foodorder.repository.MenuItemRepository;
import com.saveur.foodorder.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    @Autowired private MenuItemRepository menuRepo;
    @Autowired private UserRepository     userRepo;
    @Autowired private PasswordEncoder    passwordEncoder;

    // FIX: Read admin credentials from environment variables, never hard-coded
    @Value("${admin.email:admin@saveur.com}")
    private String adminEmail;

    @Value("${admin.password:changeme_on_first_run}")
    private String adminPassword;

    @Override
    public void run(String... args) {
        if (menuRepo.count() == 0) {
            seedMenu();
        }
        if (userRepo.count() == 0) {
            seedAdminUser();
        }
    }

    private void seedAdminUser() {
        // FIX: Validate that a real password was configured
        if (adminPassword.equals("changeme_on_first_run") || adminPassword.length() < 8) {
            log.warn("⚠️  Admin password is using default/weak value. Set ADMIN_PASSWORD env var before production use.");
        }
        User admin = new User();
        admin.setFirstName("Admin");
        admin.setLastName("Saveur");
        admin.setEmail(adminEmail);
        admin.setPassword(passwordEncoder.encode(adminPassword));
        admin.setRole(User.Role.ADMIN);
        userRepo.save(admin);
        // FIX: Log to SLF4J (can be suppressed in prod), never print credentials
        log.info("✅ Admin user seeded with email: {}", adminEmail);
    }

    private void seedMenu() {
        Object[][] items = {
            // name, desc, price, category, categoryLabel, categoryClass, emoji, veg, prepTime, rating, reviews
            {"Chicken Ramen Bowl",   "Rich tonkotsu broth, slow-cooked chicken, soft egg, nori.",           320.0, "main", "Main Course", "main", "🍜", false, 25, 4.8, 142},
            {"Margherita Pizza",     "Classic tomato base, fresh mozzarella, basil on thin crust.",         280.0, "main", "Main Course", "main", "🍕", true,  20, 4.7, 210},
            {"Butter Chicken Curry", "Tender chicken in rich, creamy tomato-butter sauce.",                 350.0, "main", "Main Course", "main", "🍛", false, 30, 4.9, 305},
            {"Dal Tadka",            "Yellow lentils tempered with cumin, ghee, garlic and tomatoes.",      220.0, "main", "Main Course", "main", "🫕", true,  25, 4.6, 180},
            {"Grilled Salmon",       "Atlantic salmon fillet with lemon butter, seasonal vegetables.",       490.0, "main", "Main Course", "main", "🐟", false, 35, 4.9, 98 },
            {"Garden Salad",         "Mixed greens, cucumber, cherry tomatoes, balsamic vinaigrette.",      180.0, "app",  "Appetizer",   "app",  "🥗", true,  10, 4.5, 88 },
            {"Bruschetta",           "Toasted bread rubbed with garlic, topped with fresh tomatoes.",       160.0, "app",  "Appetizer",   "app",  "🥖", true,  12, 4.6, 64 },
            {"Crispy Wings",         "Golden chicken wings with house hot sauce and ranch dip.",            240.0, "app",  "Appetizer",   "app",  "🍗", false, 18, 4.7, 177},
            {"Spring Rolls (4pcs)",  "Crispy vegetable rolls served with sweet chilli sauce.",              150.0, "app",  "Appetizer",   "app",  "🥟", true,  15, 4.5, 120},
            {"Mango Lassi",          "Chilled blended mango, yoghurt, honey and cardamom.",                120.0, "bev",  "Beverage",    "bev",  "🥭", true,  5,  4.9, 220},
            {"Cold Brew Coffee",     "Slow-steeped 24-hour cold brew, served over ice.",                   140.0, "bev",  "Beverage",    "bev",  "☕", true,  3,  4.7, 130},
            {"Watermelon Juice",     "Freshly pressed watermelon with a squeeze of lime.",                 100.0, "bev",  "Beverage",    "bev",  "🍉", true,  4,  4.8, 95 },
            {"Masala Chai",          "Spiced Indian tea brewed with ginger, cardamom and milk.",            80.0, "bev",  "Beverage",    "bev",  "🍵", true,  5,  4.9, 310},
            {"Chocolate Lava Cake",  "Warm chocolate cake with gooey molten centre and vanilla ice cream.",220.0, "des",  "Dessert",     "des",  "🍫", true,  15, 4.9, 290},
            {"Mango Panna Cotta",    "Silky Italian panna cotta set with fresh mango coulis.",              190.0, "des",  "Dessert",     "des",  "🍮", true,  12, 4.8, 115},
            {"Gulab Jamun (4pcs)",   "Soft milk-solid balls soaked in rose-cardamom sugar syrup.",         140.0, "des",  "Dessert",     "des",  "🟤", true,  8,  5.0, 400},
        };

        for (Object[] d : items) {
            MenuItem m = new MenuItem();
            m.setName((String) d[0]);
            m.setDescription((String) d[1]);
            m.setPrice((Double) d[2]);
            m.setCategory((String) d[3]);
            m.setCategoryLabel((String) d[4]);
            m.setCategoryClass((String) d[5]);
            m.setEmoji((String) d[6]);
            m.setVeg((Boolean) d[7]);
            m.setPrepTime((Integer) d[8]);
            m.setRating(((Number) d[9]).doubleValue());
            m.setReviews((Integer) d[10]);
            menuRepo.save(m);
        }
        log.info("✅ Menu seeded with {} items.", menuRepo.count());
    }
}
