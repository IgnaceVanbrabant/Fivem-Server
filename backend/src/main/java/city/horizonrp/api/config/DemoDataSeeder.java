package city.horizonrp.api.config;

import city.horizonrp.api.domain.Order;
import city.horizonrp.api.domain.OrderItem;
import city.horizonrp.api.domain.Role;
import city.horizonrp.api.domain.StoreItem;
import city.horizonrp.api.domain.SupportMessage;
import city.horizonrp.api.domain.SupportTicket;
import city.horizonrp.api.domain.User;
import city.horizonrp.api.repository.OrderRepository;
import city.horizonrp.api.repository.RoleRepository;
import city.horizonrp.api.repository.StoreItemRepository;
import city.horizonrp.api.repository.SupportTicketRepository;
import city.horizonrp.api.repository.UserRepository;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * DEV/DEMO ONLY: fills the city with life so the showcase feels real —
 * a few dozen citizens, staff moderators, purchase history and support
 * tickets in every state. Only active under the "dev" profile; never in
 * production. Idempotent: skipped entirely once demo_user exists.
 *
 * Login accounts (unchanged):
 *   user  demo_user  / DemoUser123!
 *   staff demo_staff / DemoStaff123!
 */
@Configuration
@Profile("dev")
public class DemoDataSeeder {

    private static final Logger log = LoggerFactory.getLogger(DemoDataSeeder.class);

    /** Deterministic pseudo-randomness so every fresh DB looks the same. */
    private static final long RANDOM_SEED = 20260703L;

    private static final String[] CITIZENS = {
            "riley_vega", "compass_kid", "mona_switch", "dockside_dan", "vinewood_vic",
            "sable_cruz", "night_owl_nina", "paleto_pete", "harbor_hank", "juke_joint_j",
            "miss_meridian", "turbo_tessa", "grove_st_gabe", "lazlo_fan_99", "quiet_quinn",
            "sunset_sofia", "wrench_walt", "casino_carl", "bayview_bree", "mount_chiliad_mo",
            "neon_nadia", "old_town_otis", "route68_ruby", "pillbox_paz",
    };

    private static final String[] STAFF_MODS = { "mod_marrow", "mod_juniper", "mod_circuit" };

    private record TicketSeed(String subject, SupportTicket.Status status, String[][] thread) {}

    /** thread entries: {"u", body} = citizen message, {"s", body} = staff reply. */
    private static final TicketSeed[] TICKETS = {
            new TicketSeed("My car vanished from garage slot 3", SupportTicket.Status.PENDING, new String[][] {
                    { "u", "Parked my Sultan Classic last night, logged in today and slot 3 is empty. No impound record either." },
                    { "s", "Checked the garage logs — looks like the slot desynced during the 3am restart. We've restored the vehicle, can you confirm?" },
            }),
            new TicketSeed("Refund request: bought Bronze Priority twice", SupportTicket.Status.CLOSED, new String[][] {
                    { "u", "Double-clicked checkout and got charged twice for Bronze Priority. Can I get one refunded?" },
                    { "s", "No problem — the duplicate order is refunded and the extra 30 days were removed. Sorry about that!" },
                    { "u", "That was fast, thanks!" },
            }),
            new TicketSeed("Report: RDM at Legion Square meet", SupportTicket.Status.PENDING, new String[][] {
                    { "u", "Player in a red Night Runner ran over half the car meet with zero RP buildup. Clip attached in Discord #reports." },
                    { "s", "Thanks for the clip — we've identified the player and opened a case. You'll get a verdict note here once it's decided." },
            }),
            new TicketSeed("Business payroll not paying employees", SupportTicket.Status.OPEN, new String[][] {
                    { "u", "I own the Downtown Diner and my two hired staff didn't receive yesterday's payroll even though the till shows profit." },
            }),
            new TicketSeed("Whitelist application stuck on review", SupportTicket.Status.CLOSED, new String[][] {
                    { "u", "Applied five days ago and the portal still says 'in review'. Normal?" },
                    { "s", "We had a backlog after the season launch — your application was approved this morning. Welcome to the city!" },
            }),
            new TicketSeed("Lost connection during heist, items gone", SupportTicket.Status.PENDING, new String[][] {
                    { "u", "Server crashed mid-scene and my character's bag items disappeared on relog." },
                    { "s", "Crash rollbacks restore inventory automatically within the hour — is everything back on your end?" },
                    { "u", "Bag is back but the lockpicks are still missing." },
                    { "s", "Lockpicks re-added manually. Flagging the edge case to the dev team — thanks for the patience." },
            }),
            new TicketSeed("Question about car club livery rules", SupportTicket.Status.CLOSED, new String[][] {
                    { "u", "Are custom liveries with real-world brand logos allowed for the car club pack?" },
                    { "s", "Real-world trademarks aren't allowed, fictional parodies are fine. There's a template pack in #car-club on Discord." },
            }),
            new TicketSeed("Stuck in the ocean after ferry desync", SupportTicket.Status.CLOSED, new String[][] {
                    { "u", "Ferry desynced and dropped my character in the water — now I spawn swimming and drown instantly." },
                    { "s", "Teleported your character to the Del Perro pier and topped up your health. Safe travels!" },
            }),
            new TicketSeed("Suggestion: add bicycle courier job", SupportTicket.Status.OPEN, new String[][] {
                    { "u", "Low-stakes starter job idea: bicycle courier for the downtown district, pays per delivery, no license needed." },
            }),
            new TicketSeed("Radio host slot double-booked", SupportTicket.Status.PENDING, new String[][] {
                    { "u", "Booked the 8pm slot on city radio but the calendar shows someone else at the same time." },
                    { "s", "The booking tool allowed an overlap during maintenance — we've moved you to 9pm with an extra half hour as an apology." },
            }),
            new TicketSeed("Can't link my Discord ID", SupportTicket.Status.CLOSED, new String[][] {
                    { "u", "Dashboard says 'invalid Discord ID' whatever I type." },
                    { "s", "Use the numeric ID from Discord's developer mode rather than your handle — the field hint now explains this too." },
                    { "u", "Worked, cheers." },
            }),
            new TicketSeed("Arcade cabinets frozen since patch", SupportTicket.Status.OPEN, new String[][] {
                    { "u", "All four cabinets in Pixel Palace show a black screen since yesterday's patch. Customers are asking refunds!" },
            }),
            new TicketSeed("Appeal: 24h ban for NVL", SupportTicket.Status.CLOSED, new String[][] {
                    { "u", "I got banned for jumping off the pier during a robbery — I want to appeal, my character canonically can't swim so it was RP." },
                    { "s", "Reviewed with a second moderator: the clip shows clear NVL under fire. Ban stands, but thanks for appealing properly through a ticket." },
            }),
            new TicketSeed("Motel room booking shows wrong price", SupportTicket.Status.PENDING, new String[][] {
                    { "u", "Paleto Bay Motel lists rooms at $80 but charges $120 at the desk." },
                    { "s", "The desk script wasn't updated with the new price sheet — fix is in tonight's restart. We've refunded the difference." },
            }),
            new TicketSeed("Thank you note for the events team", SupportTicket.Status.CLOSED, new String[][] {
                    { "u", "The harbor festival storyline last weekend was incredible. Just wanted to say thanks — best RP I've had in years." },
                    { "s", "Passing this on to the events team — notes like this genuinely make their week. See you at the next one!" },
            }),
            new TicketSeed("Garage queue eats my keybind", SupportTicket.Status.OPEN, new String[][] {
                    { "u", "When two people use the Harbor Garage lift at once, the interact key stops responding for both." },
            }),
            new TicketSeed("Photographer pass drone clips through walls", SupportTicket.Status.PENDING, new String[][] {
                    { "u", "The cosmetic drone from the photographer pass clips into interiors, which feels like it could be abused for metagaming." },
                    { "s", "Good catch — we've capped the drone to exterior spaces until the collision fix ships. Appreciate the responsible report." },
            }),
            new TicketSeed("Cab depot dispatch radio static", SupportTicket.Status.CLOSED, new String[][] {
                    { "u", "Dispatch channel is pure static after the voice update." },
                    { "s", "Voice codec mismatch on our end — patched an hour ago. Restart your client and it should be crystal clear." },
            }),
    };

    @Bean
    CommandLineRunner seedDemoData(UserRepository users, RoleRepository roles, PasswordEncoder encoder,
                                   StoreItemRepository storeItems, OrderRepository orders,
                                   SupportTicketRepository tickets) {
        return args -> {
            if (users.existsByUsernameIgnoreCase("demo_user")) {
                return;
            }
            Role userRole = roles.findByName(Role.USER).orElseThrow();
            Role staffRole = roles.findByName(Role.STAFF).orElseThrow();
            Random random = new Random(RANDOM_SEED);

            // --- Login accounts (documented in the README) -------------
            User demoUser = newUser("demo_user", encoder.encode("DemoUser123!"), userRole, null);
            demoUser.setFivemId("license:2f1e4d9c8b7a");
            demoUser.setDiscordId("demo_user#0001");
            users.save(demoUser);

            User demoStaff = newUser("demo_staff", encoder.encode("DemoStaff123!"), userRole, staffRole);
            users.save(demoStaff);

            // --- Cast of citizens & moderators --------------------------
            // One shared hash for generated accounts keeps startup fast;
            // these accounts are demo fixtures, not real logins.
            String citizenHash = encoder.encode("Citizen#" + UUID.randomUUID());

            List<User> staffTeam = new ArrayList<>(List.of(demoStaff));
            for (String name : STAFF_MODS) {
                User mod = newUser(name, citizenHash, userRole, staffRole);
                staffTeam.add(users.save(mod));
            }

            List<User> citizens = new ArrayList<>();
            for (int i = 0; i < CITIZENS.length; i++) {
                User citizen = newUser(CITIZENS[i], citizenHash, userRole, null);
                if (i % 2 == 0) {
                    citizen.setFivemId("license:" + Long.toHexString(0x1000000000L + random.nextInt(1 << 30)));
                }
                if (i % 3 == 0) {
                    citizen.setDiscordId(CITIZENS[i] + "#" + (1000 + random.nextInt(9000)));
                }
                citizens.add(users.save(citizen));
            }

            // --- Purchase history ---------------------------------------
            List<StoreItem> catalog = storeItems.findAll();
            int orderCount = 0;
            if (!catalog.isEmpty()) {
                // demo_user gets a visible history for the dashboard demo.
                orderCount += seedOrders(orders, demoUser, catalog, 3, random);
                for (User citizen : citizens) {
                    orderCount += seedOrders(orders, citizen, catalog, random.nextInt(4), random);
                }
            }

            // --- Support tickets in every state --------------------------
            // demo_user owns the first two so the logged-in demo has threads.
            // Also ensure every citizen has at least one ticket containing
            // back-and-forth chat so staff tooling always has realistic data.
            int ticketCount = 0;
            Set<Long> citizensWithTickets = new HashSet<>();
            for (int i = 0; i < TICKETS.length; i++) {
                User owner = i < 2 ? demoUser : citizens.get((i - 2) % citizens.size());
                User staff = staffTeam.get(random.nextInt(staffTeam.size()));
                seedTicket(tickets, TICKETS[i], owner, staff);
                if (!owner.getId().equals(demoUser.getId())) {
                    citizensWithTickets.add(owner.getId());
                }
                ticketCount++;
            }
            for (User citizen : citizens) {
                if (citizensWithTickets.contains(citizen.getId())) {
                    continue;
                }
                User staff = staffTeam.get(random.nextInt(staffTeam.size()));
                seedTicket(tickets, fallbackTicketFor(citizen.getUsername()), citizen, staff);
                ticketCount++;
            }

            log.info("Seeded demo world: {} citizens, {} staff, {} orders, {} tickets "
                            + "(dev profile only — demo_user / demo_staff to log in)",
                    citizens.size() + 1, staffTeam.size(), orderCount, ticketCount);
        };
    }

    private static User newUser(String username, String passwordHash, Role userRole, Role staffRole) {
        User user = new User();
        user.setUsername(username);
        user.setEmail(username.replace('_', '.') + "@example.com");
        user.setPasswordHash(passwordHash);
        user.getRoles().add(userRole);
        if (staffRole != null) {
            user.getRoles().add(staffRole);
        }
        return user;
    }

    private static int seedOrders(OrderRepository orders, User buyer, List<StoreItem> catalog,
                                  int count, Random random) {
        for (int i = 0; i < count; i++) {
            Order order = new Order();
            order.setUser(buyer);

            long total = 0;
            int lines = 1 + random.nextInt(2);
            for (int line = 0; line < lines; line++) {
                StoreItem item = catalog.get(random.nextInt(catalog.size()));
                int quantity = item.getBillingPeriodDays() == null && random.nextInt(5) == 0 ? 2 : 1;
                OrderItem orderItem = new OrderItem();
                orderItem.setStoreItem(item);
                orderItem.setItemName(item.getName());
                orderItem.setUnitPriceCents(item.getPriceCents());
                orderItem.setQuantity(quantity);
                order.addItem(orderItem);
                total += item.getPriceCents() * quantity;
            }
            order.setTotalCents(total);
            // Mostly PAID with the occasional refund so staff views vary.
            order.setStatus(random.nextInt(10) == 0 ? Order.Status.REFUNDED : Order.Status.PAID);
            order.setPaymentRef("MOCK-" + UUID.randomUUID());
            orders.save(order);
        }
        return count;
    }

    private static void seedTicket(SupportTicketRepository tickets, TicketSeed seed, User owner, User staff) {
        SupportTicket ticket = new SupportTicket();
        ticket.setUser(owner);
        ticket.setSubject(seed.subject());
        ticket.setStatus(seed.status());
        for (String[] entry : seed.thread()) {
            SupportMessage message = new SupportMessage();
            boolean fromStaff = "s".equals(entry[0]);
            message.setSender(fromStaff ? staff : owner);
            message.setFromStaff(fromStaff);
            message.setBody(entry[1]);
            ticket.addMessage(message);
        }
        tickets.save(ticket);
    }

    private static TicketSeed fallbackTicketFor(String username) {
        return new TicketSeed(
                "Follow-up help request from " + username,
                SupportTicket.Status.PENDING,
                new String[][] {
                        { "u", "Quick follow-up from " + username
                                + ": my dashboard data looks stale after relog. Can someone verify cache sync?" },
                        { "s", "Thanks for reporting this. We refreshed your account cache and can confirm your latest data "
                                + "is now visible." },
                }
        );
    }
}
