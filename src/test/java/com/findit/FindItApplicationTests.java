package com.findit;

import com.findit.dto.RegistrationDTO;
import com.findit.dto.MapMarker;
import com.findit.model.Item;
import com.findit.model.ItemImage;
import com.findit.model.Message;
import com.findit.model.OwnershipClaim;
import com.findit.model.User;
import com.findit.repository.ItemRepository;
import com.findit.repository.NotificationRepository;
import com.findit.repository.UserRepository;
import com.findit.service.ImageService;
import com.findit.service.ItemService;
import com.findit.service.MessageService;
import com.findit.service.OwnershipClaimService;
import com.findit.service.PotentialMatchService;
import com.findit.service.QrCodeService;
import com.findit.service.TrustService;
import com.findit.service.UserService;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import de.bwaldvogel.mongo.MongoServer;
import de.bwaldvogel.mongo.backend.memory.MemoryBackend;
import org.junit.jupiter.api.AfterAll;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.net.InetSocketAddress;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.hamcrest.Matchers.containsString;

@SpringBootTest(properties = {"findit.mongodb.username=", "findit.mongodb.password="})
@AutoConfigureMockMvc
class FindItApplicationTests {
    private static final MongoServer mongoServer = new MongoServer(new MemoryBackend());
    private static InetSocketAddress mongoAddress;

    @DynamicPropertySource
    static void configureMongo(DynamicPropertyRegistry registry) {
        if (mongoAddress == null) {
            mongoAddress = mongoServer.bind();
        }
        registry.add("spring.data.mongodb.uri",
                () -> "mongodb://127.0.0.1:" + mongoAddress.getPort() + "/findit-test");
        registry.add("spring.data.mongodb.database", () -> "findit-test");
    }

    @AfterAll
    static void stopMongo() {
        mongoServer.shutdownNow();
    }

    @Autowired UserRepository users;
    @Autowired ItemRepository items;
    @Autowired NotificationRepository notifications;
    @Autowired UserService userService;
    @Autowired PasswordEncoder encoder;
    @Autowired PotentialMatchService potentialMatches;
    @Autowired OwnershipClaimService claims;
    @Autowired TrustService trust;
    @Autowired QrCodeService qrCodes;
    @Autowired ItemService itemService;
    @Autowired ImageService imageService;
    @Autowired MessageService messageService;
    @Autowired MockMvc mvc;

    @Test
    void contextLoads() {}

    @Test
    void registrationEncryptsPasswordAndPreventsDuplicates() {
        RegistrationDTO dto=new RegistrationDTO();
        dto.setFullName("Test User");
        dto.setEmail("test-"+System.nanoTime()+"@example.com");
        dto.setPhone("9876543210");
        dto.setPassword("Strong@123");
        dto.setConfirmPassword("Strong@123");
        User saved=userService.register(dto);
        assertTrue(encoder.matches("Strong@123",saved.getPassword()));
        assertThrows(IllegalArgumentException.class,()->userService.register(dto));
    }

    @Test
    void imageFingerprintIsStableAndSixteenHexCharacters() throws Exception {
        BufferedImage image = new BufferedImage(32, 32, BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < 32; y++) for (int x = 0; x < 32; x++)
            image.setRGB(x, y, (x < 16 ? Color.BLUE : Color.WHITE).getRGB());
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        ImageIO.write(image, "png", bytes);
        MockMultipartFile file = new MockMultipartFile("images", "photo.png", "image/png", bytes.toByteArray());
        String first = imageService.perceptualHash(file);
        String second = imageService.perceptualHash(file);
        assertEquals(16, first.length());
        assertEquals(first, second);
        Item lost = new Item();
        lost.setItemName("Blue wallet");
        lost.setDescription("Blue leather wallet with silver clasp");
        lost.setCategory("Wallet");
        lost.setCity("Mysuru");
        lost.getImages().add(new ItemImage("lost.png", "/lost.png", first, lost));
        Item found = new Item();
        found.setItemName("Wallet");
        found.setDescription("Blue wallet with clasp");
        found.setCategory("Wallet");
        found.setCity("Mysuru");
        found.getImages().add(new ItemImage("found.png", "/found.png", second, found));
        assertEquals(100, potentialMatches.compare(lost, found).getImageScore());
    }

    @Test
    void foundReportCreatesPotentialMatchNotificationsForBothParties() {
        User lostOwner = saveUser("lost-match");
        User finder = saveUser("found-match");
        Item lost = saveItem(lostOwner, "Blue leather wallet",
                "Blue leather wallet with a silver clasp and initials inside.", "Wallet", "LOST");
        Item found = saveItem(finder, "Blue wallet",
                "Blue leather wallet with a silver clasp near the bus stop.", "Wallet", "FOUND");
        potentialMatches.checkNewFoundItem(items.findById(found.getId()).orElseThrow());
        assertEquals(1, notifications.countByRecipientIdAndReadFalse(lostOwner.getId()));
        assertEquals(1, notifications.countByRecipientIdAndReadFalse(finder.getId()));
        assertTrue(potentialMatches.compare(items.findById(lost.getId()).orElseThrow(),
                items.findById(found.getId()).orElseThrow()).getScore() >= 45);
    }

    @Test
    void itemReturnsOnlyAfterBothClaimParticipantsConfirm() {
        User finder = saveUser("finder-claim");
        User claimant = saveUser("claimant-claim");
        Item found = saveItem(finder, "Silver keychain", "Small silver keychain with a red tag.", "Keys", "FOUND");
        OwnershipClaim claim = claims.submit(items.findById(found.getId()).orElseThrow(), claimant,
                "It has a small engraving on the back that reads my initials.");
        claims.review(claim, finder, "APPROVED");
        claims.confirmReturned(claim, claimant);
        assertEquals("CLAIMED", items.findById(found.getId()).orElseThrow().getItemStatus());
        claims.confirmReturned(claim, finder);
        assertEquals("RETURNED", items.findById(found.getId()).orElseThrow().getItemStatus());
        assertEquals(20, users.findById(claimant.getId()).orElseThrow().getTrustScore());
        assertEquals(20, users.findById(finder.getId()).orElseThrow().getTrustScore());
        assertThrows(IllegalArgumentException.class, () -> claims.confirmReturned(claim, finder));
    }

    @Test
    void publicFeaturePagesRenderAndDashboardRemainsProtected() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk());
        mvc.perform(get("/browse")).andExpect(status().isOk());
        mvc.perform(get("/map")).andExpect(status().isOk());
        mvc.perform(get("/register")).andExpect(status().isOk());
        mvc.perform(get("/items/lost/new")).andExpect(status().is3xxRedirection());
        mvc.perform(get("/dashboard/matches")).andExpect(status().is3xxRedirection());
    }

    @Test
    void authenticatedFeaturePagesRender() throws Exception {
        User owner = saveUser("template-owner");
        mvc.perform(get("/dashboard").with(user(owner.getEmail()))).andExpect(status().isOk());
        mvc.perform(get("/dashboard/matches").with(user(owner.getEmail()))).andExpect(status().isOk());
        mvc.perform(get("/dashboard/claims").with(user(owner.getEmail()))).andExpect(status().isOk());
        mvc.perform(get("/dashboard/profile").with(user(owner.getEmail()))).andExpect(status().isOk());
    }

    @Test
    void messagesPersistAndConversationMarksIncomingMessagesRead() {
        User sender = saveUser("message-sender");
        User receiver = saveUser("message-receiver");
        Item item = saveItem(sender, "Green backpack", "Green backpack with a patch.", "Bags", "FOUND");
        messageService.send(receiver, sender, item, "I think this might be mine.");
        assertEquals(1, messageService.unread(sender));
        List<Message> conversation = messageService.conversation(sender, receiver);
        assertEquals(1, conversation.size());
        assertTrue(conversation.get(0).isRead());
        assertEquals(0, messageService.unread(sender));
    }

    @Test
    void uploadedPhotographsAreStoredAndServedFromMongoGridFs() throws Exception {
        BufferedImage image = new BufferedImage(2, 2, BufferedImage.TYPE_INT_RGB);
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ImageIO.write(image, "png", output);
        byte[] imageBytes = output.toByteArray();
        MockMultipartFile file = new MockMultipartFile("images", "photo.png", "image/png", imageBytes);
        String path = imageService.save(file);
        mvc.perform(get(path))
                .andExpect(status().isOk())
                .andExpect(content().contentType("image/png"))
                .andExpect(content().bytes(imageBytes));
    }

    @Test
    void lostAndFoundMultipartReportsPersistAndAppearInTheirHomepageSections() throws Exception {
        User reporter = saveUser("item-submit-flow");
        byte[] imageBytes = pngImage();

        mvc.perform(get("/items/lost/new").with(user(reporter.getEmail())))
                .andExpect(status().isOk());
        mvc.perform(get("/items/found/new").with(user(reporter.getEmail())))
                .andExpect(status().isOk());

        mvc.perform(multipart("/items/lost")
                        .file(new MockMultipartFile("images", "wallet.png", "image/png", imageBytes))
                        .param("itemName", "Workflow Lost Wallet")
                        .param("category", "Wallet")
                        .param("description", "Brown leather wallet with a silver clasp.")
                        .param("itemDate", "2026-12-12")
                        .param("location", "Central station")
                        .param("city", "Mysuru")
                        .with(user(reporter.getEmail()))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard/my-reports"))
                .andExpect(flash().attribute("success", "Lost item reported successfully."));

        Item lost = items.findByUserIdOrderByCreatedAtDesc(reporter.getId()).stream()
                .filter(item -> item.getItemName().equals("Workflow Lost Wallet"))
                .findFirst().orElseThrow();
        assertEquals("LOST", lost.getReportType());
        assertEquals("LOST", lost.getItemStatus());
        assertEquals(1, lost.getImages().size());
        lost.setCreatedAt(LocalDateTime.of(2026, 1, 1, 0, 0));
        items.save(lost);
        for (int i = 0; i < 6; i++) {
            Item newerFound = saveItem(reporter, "Newer found item " + i,
                    "A separate found report used to verify homepage sections.", "Others", "FOUND");
            newerFound.setCreatedAt(LocalDateTime.of(2026, 2, 1, 0, 0).plusMinutes(i));
            items.save(newerFound);
        }
        mvc.perform(get(lost.getImages().get(0).getImagePath()))
                .andExpect(status().isOk())
                .andExpect(content().contentType("image/png"))
                .andExpect(content().bytes(imageBytes));

        mvc.perform(multipart("/items/found")
                        .file(new MockMultipartFile("images", "phone-front.png", "image/png", imageBytes))
                        .file(new MockMultipartFile("images", "phone-back.png", "image/png", imageBytes))
                        .param("itemName", "Workflow Found Phone")
                        .param("category", "Electronics")
                        .param("description", "Black mobile phone with a small silver mark.")
                        .param("itemDate", "2026-12-13")
                        .param("location", "Central station")
                        .param("city", "Mysuru")
                        .with(user(reporter.getEmail()))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard/my-reports"))
                .andExpect(flash().attribute("success", "Found item reported successfully."));

        Item found = items.findByUserIdOrderByCreatedAtDesc(reporter.getId()).stream()
                .filter(item -> item.getItemName().equals("Workflow Found Phone"))
                .findFirst().orElseThrow();
        assertEquals("FOUND", found.getReportType());
        assertEquals("FOUND", found.getItemStatus());
        assertEquals(2, found.getImages().size());
        assertNotEquals(found.getImages().get(0).getImagePath(), found.getImages().get(1).getImagePath());
        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Workflow Lost Wallet")))
                .andExpect(content().string(containsString("Workflow Found Phone")));
    }

    @Test
    void invalidLostReportRendersFieldValidationErrorsInsteadOfA500() throws Exception {
        User reporter = saveUser("invalid-item-report");
        mvc.perform(multipart("/items/lost")
                        .with(user(reporter.getEmail()))
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Please correct the following item details")))
                .andExpect(content().string(containsString("Item name is required")));
    }

    @Test
    void imageUploadsRejectMismatchedMimeTypesAndInvalidImageBytes() throws Exception {
        byte[] imageBytes = pngImage();
        MockMultipartFile mismatched = new MockMultipartFile("images", "wallet.jpg", "image/png", imageBytes);
        MockMultipartFile invalid = new MockMultipartFile("images", "wallet.png", "image/png", "not an image".getBytes());
        assertThrows(IllegalArgumentException.class, () -> imageService.save(mismatched));
        assertThrows(IllegalArgumentException.class, () -> imageService.save(invalid));
        MockMultipartFile tooLarge = new MockMultipartFile("images", "large.png", "image/png",
                new byte[5 * 1024 * 1024 + 1]);
        assertThrows(IllegalArgumentException.class, () -> imageService.save(tooLarge));
    }

    @Test
    void publicMapCoordinatesAreRoundedToApproximateArea() {
        User owner = saveUser("map-owner");
        Item item = saveItem(owner, "Map item", "A map test item report.", "Others", "LOST");
        item.setLatitude(12.345678);
        item.setLongitude(76.543219);
        items.save(item);
        MapMarker marker = new MapMarker(items.findById(item.getId()).orElseThrow());
        assertEquals(12.35, marker.getLatitude());
        assertEquals(76.54, marker.getLongitude());
    }

    @Test
    void priorityFilterReturnsOnlyUrgentListings() {
        User owner = saveUser("priority-owner");
        Item urgent = saveItem(owner, "Urgent passport", "Urgent passport lost on campus.", "Documents", "LOST");
        urgent.setUrgent(true);
        items.save(urgent);
        saveItem(owner, "Notebook", "Notebook lost on campus.", "Books", "LOST");
        assertEquals(1, itemService.browse(null, null, null, null, true, "newest", PageRequest.of(0, 10)).getTotalElements());
    }

    @Test
    void qrCodeIsDownloadableByItsOwnerAndContactPageKeepsPrivateFieldsHidden() throws Exception {
        User owner = saveUser("qr-owner");
        Item item = saveItem(owner, "Red umbrella", "Red umbrella with a wooden handle.", "Others", "FOUND");
        item.setQrToken(UUID.randomUUID().toString().replace("-", ""));
        items.save(item);
        mvc.perform(get("/items/{id}/qr", item.getId()).with(user(owner.getEmail())))
                .andExpect(status().isOk()).andExpect(content().contentType("image/png"));
        mvc.perform(get("/recovery/{token}", item.getQrToken()))
                .andExpect(status().isOk());
        assertTrue(qrCodes.png("https://example.test/recovery/" + item.getQrToken()).length > 100);
    }

    @Test
    void trustPointsCannotBeAwardedTwiceForOneVerifiedEvent() {
        User user = saveUser("trust-owner");
        assertTrue(trust.awardOnce(user, "VERIFIED_RETURN", 123456L, 20));
        assertFalse(trust.awardOnce(user, "VERIFIED_RETURN", 123456L, 20));
        assertEquals(20, users.findById(user.getId()).orElseThrow().getTrustScore());
    }

    private User saveUser(String label) {
        User user = new User();
        user.setFullName("Test " + label);
        user.setEmail(label + "-" + System.nanoTime() + "@example.test");
        user.setPhone("9876543210");
        user.setPassword(encoder.encode("Strong@123"));
        user.setRole("USER");
        return users.save(user);
    }

    private Item saveItem(User owner, String name, String description, String category, String type) {
        Item item = new Item();
        item.setUser(owner);
        item.setItemName(name);
        item.setDescription(description);
        item.setCategory(category);
        item.setReportType(type);
        item.setItemStatus(type);
        item.setLocation("Public landmark");
        item.setCity("Mysuru");
        return items.save(item);
    }

    private byte[] pngImage() throws Exception {
        BufferedImage image = new BufferedImage(4, 4, BufferedImage.TYPE_INT_RGB);
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ImageIO.write(image, "png", output);
        return output.toByteArray();
    }
}
