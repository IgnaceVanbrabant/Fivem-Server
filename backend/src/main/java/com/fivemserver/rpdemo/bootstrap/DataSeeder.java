package com.fivemserver.rpdemo.bootstrap;

import com.fivemserver.rpdemo.config.AppProperties;
import com.fivemserver.rpdemo.domain.ItemKind;
import com.fivemserver.rpdemo.domain.Role;
import com.fivemserver.rpdemo.domain.RoleName;
import com.fivemserver.rpdemo.domain.StoreCategory;
import com.fivemserver.rpdemo.domain.StoreItem;
import com.fivemserver.rpdemo.domain.User;
import com.fivemserver.rpdemo.repository.RoleRepository;
import com.fivemserver.rpdemo.repository.StoreCategoryRepository;
import com.fivemserver.rpdemo.repository.StoreItemRepository;
import com.fivemserver.rpdemo.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

/**
 * Seeds demo accounts and a small store catalogue on startup (demo mode only).
 * Passwords are hashed here with the configured BCrypt strength rather than
 * being baked into schema.sql. Roles + categories come from the migration.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final AppProperties props;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final StoreCategoryRepository categoryRepository;
    private final StoreItemRepository itemRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(AppProperties props,
                      UserRepository userRepository,
                      RoleRepository roleRepository,
                      StoreCategoryRepository categoryRepository,
                      StoreItemRepository itemRepository,
                      PasswordEncoder passwordEncoder) {
        this.props = props;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.categoryRepository = categoryRepository;
        this.itemRepository = itemRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (!props.getSecurity().isSeedDemoData()) {
            return;
        }
        ensureRoles();
        seedUsers();
        seedStoreItems();
    }

    private void ensureRoles() {
        for (RoleName name : RoleName.values()) {
            roleRepository.findByName(name).orElseGet(() -> roleRepository.save(new Role(name)));
        }
    }

    private void seedUsers() {
        if (userRepository.count() > 0) {
            return;
        }
        Role userRole = roleRepository.findByName(RoleName.ROLE_USER).orElseThrow();
        Role staffRole = roleRepository.findByName(RoleName.ROLE_STAFF).orElseThrow();
        Role adminRole = roleRepository.findByName(RoleName.ROLE_ADMIN).orElseThrow();

        // NOTE: demo credentials — for local showcase only, never for production.
        createUser("player", "player@example.com", "Player#1234", "Jordan Vance", Set.of(userRole));
        createUser("staff", "staff@example.com", "Staff#1234", "Casey Mod", Set.of(userRole, staffRole));
        createUser("admin", "admin@example.com", "Admin#1234", "Alex Owner", Set.of(userRole, staffRole, adminRole));
        log.info("Seeded demo accounts: player / staff / admin");
    }

    private void createUser(String username, String email, String password, String displayName, Set<Role> roles) {
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setDisplayName(displayName);
        user.setRoles(new java.util.HashSet<>(roles));
        userRepository.save(user);
    }

    private void seedStoreItems() {
        if (itemRepository.count() > 0) {
            return;
        }
        StoreCategory vehicles = categoryRepository.findBySlug("vehicles").orElseThrow();
        StoreCategory businesses = categoryRepository.findBySlug("businesses").orElseThrow();
        StoreCategory melee = categoryRepository.findBySlug("melee").orElseThrow();
        StoreCategory subs = categoryRepository.findBySlug("subscriptions").orElseThrow();

        List<StoreItem> items = List.of(
                item(vehicles, ItemKind.car, "coastline-gt", "Coastline GT", 2499,
                        "A track-focused coupe with a tuned exhaust note.",
                        "https://images.unsplash.com/photo-1503376780353-7e6692767b70", null),
                item(vehicles, ItemKind.car, "harbor-cruiser", "Harbor Cruiser", 1899,
                        "Classic convertible for cruising the boulevard.",
                        "https://images.unsplash.com/photo-1552519507-da3b142c6e3d", null),
                item(vehicles, ItemKind.car, "ridgeline-4x4", "Ridgeline 4x4", 2099,
                        "Go-anywhere off-roader with a reinforced frame.",
                        "https://images.unsplash.com/photo-1533473359331-0135ef1b58bf", null),
                item(businesses, ItemKind.business, "downtown-diner", "Downtown Diner", 4999,
                        "Run a 24/7 diner — hire staff and set your own menu.",
                        "https://images.unsplash.com/photo-1517248135467-4c7edcad34c4", null),
                item(businesses, ItemKind.business, "auto-workshop", "Auto Workshop", 5999,
                        "A fully equipped garage for repairs and tuning.",
                        "https://images.unsplash.com/photo-1486262715619-67b85e0b08d3", null),
                item(melee, ItemKind.melee, "engraved-bat", "Engraved Bat (Cosmetic)", 499,
                        "A cosmetic melee skin — pure roleplay flavour.",
                        "https://images.unsplash.com/photo-1587174486073-ae5e5cff23aa", null),
                item(melee, ItemKind.melee, "chrome-crowbar", "Chrome Crowbar (Cosmetic)", 499,
                        "Shiny cosmetic crowbar skin.",
                        "https://images.unsplash.com/photo-1416339306562-f3d12fefd36f", null),
                subscription(subs, "bronze-supporter", "Bronze Supporter", 599,
                        "Cosmetic name tag + supporter badge. No gameplay advantage.", 30),
                subscription(subs, "silver-supporter", "Silver Supporter", 999,
                        "Bronze perks + custom name color + priority queue.", 30),
                subscription(subs, "gold-supporter", "Gold Supporter", 1499,
                        "Silver perks + animated tag. Still purely cosmetic/QoL.", 30)
        );
        itemRepository.saveAll(items);
        log.info("Seeded {} store items", items.size());
    }

    private StoreItem item(StoreCategory category, ItemKind kind, String slug, String name,
                           long priceCents, String description, String imageUrl, Integer periodDays) {
        StoreItem i = new StoreItem();
        i.setCategory(category);
        i.setKind(kind);
        i.setSlug(slug);
        i.setName(name);
        i.setPriceCents(priceCents);
        i.setDescription(description);
        i.setImageUrl(imageUrl);
        i.setSubscriptionPeriodDays(periodDays);
        i.setActive(true);
        return i;
    }

    private StoreItem subscription(StoreCategory category, String slug, String name,
                                   long priceCents, String description, int periodDays) {
        return item(category, ItemKind.subscription, slug, name, priceCents, description, null, periodDays);
    }
}
