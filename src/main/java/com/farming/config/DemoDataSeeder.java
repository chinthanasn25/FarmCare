package com.farming.config;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.farming.entity.ActivityLog;
import com.farming.entity.AwarenessArticle;
import com.farming.entity.Crop;
import com.farming.entity.OrganicSolution;
import com.farming.entity.Pest;
import com.farming.entity.PesticideAdvisory;
import com.farming.entity.Role;
import com.farming.entity.UserAccount;
import com.farming.repository.ActivityLogRepository;
import com.farming.repository.AwarenessArticleRepository;
import com.farming.repository.CropRepository;
import com.farming.repository.OrganicSolutionRepository;
import com.farming.repository.PestRepository;
import com.farming.repository.PesticideAdvisoryRepository;
import com.farming.repository.UserAccountRepository;

/**
 * Populates initial demonstration records when the database is empty.
 * Pesticide advisory records are explicitly marked as demonstration placeholders
 * until verified regulatory entries are imported by an administrator.
 */
@Component
public class DemoDataSeeder implements CommandLineRunner {

    private final UserAccountRepository userRepository;
    private final CropRepository cropRepository;
    private final PestRepository pestRepository;
    private final PesticideAdvisoryRepository advisoryRepository;
    private final OrganicSolutionRepository organicRepository;
    private final AwarenessArticleRepository articleRepository;
    private final ActivityLogRepository activityRepository;
    private final PasswordEncoder passwordEncoder;

    public DemoDataSeeder(UserAccountRepository userRepository,
                          CropRepository cropRepository,
                          PestRepository pestRepository,
                          PesticideAdvisoryRepository advisoryRepository,
                          OrganicSolutionRepository organicRepository,
                          AwarenessArticleRepository articleRepository,
                          ActivityLogRepository activityRepository,
                          PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.cropRepository = cropRepository;
        this.pestRepository = pestRepository;
        this.advisoryRepository = advisoryRepository;
        this.organicRepository = organicRepository;
        this.articleRepository = articleRepository;
        this.activityRepository = activityRepository;
        this.passwordEncoder = passwordEncoder;
    }

@Override
@Transactional
public void run(String... args) {
    seedUsers();

    if (cropRepository.count() == 0) {
        List<Crop> crops = seedCrops();
        List<Pest> pests = seedPests(crops);
        seedAdvisories(pests);
    } else {
        cropRepository.findAll().forEach(crop -> {
            if ("Rice".equalsIgnoreCase(crop.getName())) {
                crop.setImageUrl("/images/rice.jpg");
                cropRepository.save(crop);
            }

            if ("Cotton".equalsIgnoreCase(crop.getName())) {
                crop.setImageUrl("/images/cotton.jpg");
                cropRepository.save(crop);
            }
        });
    }

    if (organicRepository.count() == 0) {
        seedOrganicSolutions();
    }
    if (articleRepository.count() == 0) {
        seedAwarenessArticles();
    }
    if (activityRepository.count() == 0) {
        seedSampleActivity();
    }
}

    private void seedUsers() {
        if (!userRepository.existsByEmailIgnoreCase("farmer@farmcare.org")) {
            UserAccount farmer = new UserAccount();
            farmer.setFullName("Ramesh Kulkarni");
            farmer.setEmail("farmer@farmcare.org");
            farmer.setMobileNumber("+91 98765 43210");
            farmer.setPasswordHash(passwordEncoder.encode("Farmer@123"));
            farmer.setLocation("Nashik District");
            farmer.setState("Maharashtra");
            farmer.setRole(Role.FARMER);
            userRepository.save(farmer);
        }
        if (!userRepository.existsByEmailIgnoreCase("admin@farmcare.org")) {
            UserAccount admin = new UserAccount();
            admin.setFullName("Dr. Ananya Verma");
            admin.setEmail("admin@farmcare.org");
            admin.setMobileNumber("+91 98111 22334");
            admin.setPasswordHash(passwordEncoder.encode("Admin@123"));
            admin.setLocation("Pune Agricultural Hub");
            admin.setState("Maharashtra");
            admin.setRole(Role.ADMIN);
            userRepository.save(admin);
        }
    }

    private List<Crop> seedCrops() {
        Crop rice = createCrop(
                "Rice",
                "Cereal",
                "Staple wetland cereal crop thriving in warm humid climates with standing or well-regulated moisture.",
                "Kharif (June - November)",
                "Clayey loam & alluvial soil with good water retention",
                "21°C - 35°C, high humidity",
                "High (managed irrigation / puddled fields)",
                "Prepare well-levelled bunded fields, transplant healthy 21-day seedlings at proper spacing, maintain shallow water depth during vegetative growth, and drain 10 days before harvest.",
                "/images/rice.jpg"
        );

        Crop tomato = createCrop(
                "Tomato",
                "Vegetable",
                "High-value warm-season solanaceous vegetable requiring staked support, balanced nutrition, and regular scouting.",
                "Rabi & Kharif (Year-round in mild climates)",
                "Well-drained sandy loam rich in organic matter (pH 6.0 - 7.0)",
                "18°C - 28°C, sunny exposure",
                "Moderate; drip irrigation preferred to avoid foliar wetness",
                "Raise nursery seedlings under insect-proof net, transplant onto raised beds with organic mulch, provide trellising, and irrigate at the root zone to minimize leaf diseases.",
                "https://images.unsplash.com/photo-1592841200221-a6898f307baa?auto=format&fit=crop&w=900&q=80"
        );

        Crop cotton = createCrop(
                "Cotton",
                "Cash Crop",
                "Deep-rooted fiber crop sensitive to early sucking pests and bollworms; benefits strongly from trap crops.",
                "Kharif (May - December)",
                "Deep black cotton soil (Vertisols) or well-drained alluvial loam",
                "25°C - 35°C, frost-free period",
                "Moderate; critical stages at flowering and boll formation",
                "Follow recommended spacing, border the field with marigold or maize as trap/barrier crops, monitor pheromone traps weekly, and avoid waterlogging.",
                "/images/cotton.jpg"
        );

        Crop wheat = createCrop(
                "Wheat",
                "Cereal",
                "Cool-season staple grain crop valued for high yields when sown on time with balanced soil organic carbon.",
                "Rabi (November - April)",
                "Fertile clay loam to silt loam with good drainage",
                "12°C - 24°C during tillering and grain filling",
                "Moderate (4 to 6 critical irrigations including crown root initiation)",
                "Sow certified rust-tolerant varieties at optimal depth, adopt zero-tillage or residue mulching to conserve moisture, and inspect lower leaves periodically.",
                "https://images.unsplash.com/photo-1574323347407-f5e1ad6d020b?auto=format&fit=crop&w=900&q=80"
        );

        Crop potato = createCrop(
                "Potato",
                "Tuber",
                "Cool-season tuber crop requiring loose well-aerated ridges, disease-free seed tubers, and timely earthing up.",
                "Rabi (October - March)",
                "Loose sandy loam rich in compost (pH 5.5 - 6.5)",
                "15°C - 22°C for optimal tuberization",
                "Light, frequent irrigation; avoid wet foliage overnight",
                "Use certified healthy seed tubers, earth up ridges 30 days after planting to protect tubers from sunlight and moths, and practice 3-year crop rotation.",
                "https://images.unsplash.com/photo-1518977676601-b53f82aba655?auto=format&fit=crop&w=900&q=80"
        );

        Crop chilli = createCrop(
                "Chilli",
                "Spice",
                "Warm-season spice crop vulnerable to thrips and mites; responds exceptionally well to neem and reflective mulches.",
                "Kharif & Summer",
                "Well-drained loamy soil with high humus content",
                "20°C - 30°C, warm dry weather during ripening",
                "Moderate; avoid stagnation to prevent root wilt",
                "Transplant sturdy seedlings on raised beds, apply silver-black mulch or straw mulch to deter sucking pests, and maintain field sanitation.",
                "https://images.unsplash.com/photo-1588252303782-cb80119abd6d?auto=format&fit=crop&w=900&q=80"
        );

        return cropRepository.saveAll(List.of(rice, tomato, cotton, wheat, potato, chilli));
    }

    private Crop createCrop(String name, String category, String description, String season,
                            String soil, String climate, String water, String guide, String imageUrl) {
        Crop crop = new Crop();
        crop.setName(name);
        crop.setCategory(category);
        crop.setDescription(description);
        crop.setGrowingSeason(season);
        crop.setSoilType(soil);
        crop.setClimateInfo(climate);
        crop.setWaterRequirement(water);
        crop.setGrowingGuide(guide);
        crop.setImageUrl(imageUrl);
        return crop;
    }

    private List<Pest> seedPests(List<Crop> crops) {
        Crop rice = crops.get(0);
        Crop tomato = crops.get(1);
        Crop cotton = crops.get(2);
        Crop wheat = crops.get(3);
        Crop potato = crops.get(4);
        Crop chilli = crops.get(5);

        Pest bph = createPest(
                "Brown Planthopper",
                "Nilaparvata lugens",
                rice,
                "High",
                "Yellowing of lower leaves followed by circular patches of dried plants ('hopper burn') and honeydew secretion near the plant base.",
                "Nymphs and adults suck phloem sap from the basal stem, weakening tillers, causing lodging, and sharply reducing grain filling.",
                "Avoid excessive nitrogen fertilizer, alternate wetting and drying irrigation, maintain 20 cm alleyways for airflow, and conserve spider & mirid bug predators.",
                "https://images.unsplash.com/photo-1500382017468-9049fed747ef?auto=format&fit=crop&w=900&q=80"
        );

        Pest fruitBorer = createPest(
                "Tomato Fruit Borer",
                "Helicoverpa armigera",
                tomato,
                "High",
                "Small circular bore holes on green and ripening fruits, frass near entry holes, and skeletonized young leaves.",
                "Larvae feed inside developing fruits, making them unmarketable and exposing tissues to secondary fungal rot.",
                "Grow African marigold as a trap crop (1 row per 16 tomato rows), install pheromone traps (5/acre) for early monitoring, and remove damaged fruits promptly.",
                "https://images.unsplash.com/photo-1523348837708-15d4a09cfac2?auto=format&fit=crop&w=900&q=80"
        );

        Pest bollworm = createPest(
                "Pink Bollworm",
                "Pectinophora gossypiella",
                cotton,
                "High",
                "Rosetted flowers that fail to open properly, tiny entry marks on green bolls, and stained lint inside mature bolls.",
                "Larvae burrow into bolls and feed on seeds and developing lint, reducing both fiber quality and harvestable yield.",
                "Adopt timely sowing within the recommended window, install pheromone traps, remove post-harvest cotton stalks promptly, and avoid extending crop duration.",
                "https://images.unsplash.com/photo-1464226184884-fa280b87c399?auto=format&fit=crop&w=900&q=80"
        );

        Pest wheatAphid = createPest(
                "Wheat Aphid",
                "Sitobion avenae",
                wheat,
                "Moderate",
                "Clusters of soft-bodied green or brownish insects on leaves and emerging earheads, accompanied by sticky honeydew and leaf curling.",
                "Sap feeding during booting and grain filling lowers kernel weight and can transmit viral yellowing.",
                "Encourage ladybird beetles and lacewings along field margins, avoid late sowing, and inspect field borders weekly before infestations spread inward.",
                "https://images.unsplash.com/photo-1501430654243-c934cec2e1c0?auto=format&fit=crop&w=900&q=80"
        );

        Pest lateBlight = createPest(
                "Potato Late Blight",
                "Phytophthora infestans",
                potato,
                "High",
                "Water-soaked dark green to purplish-black lesions on leaf tips and margins, with white cottony growth on leaf undersides in humid mornings.",
                "Rapidly destroys foliage in cool wet weather and washes spores onto tubers, causing brown dry rot in storage.",
                "Plant certified disease-free seed tubers, maintain well-hilled ridges, avoid overhead evening irrigation, and destroy volunteer potato plants and cull piles.",
                "https://images.unsplash.com/photo-1592982537447-7440770cbfc9?auto=format&fit=crop&w=900&q=80"
        );

        Pest chilliThrips = createPest(
                "Chilli Thrips",
                "Scirtothrips dorsalis",
                chilli,
                "High",
                "Upward curling of tender leaves ('boat-shaped' leaves), silvery scarring on leaf undersides, and stunted terminal shoots.",
                "Continuous rasping and sucking on young buds and flowers causes flower drop, deformed pods, and severe yield loss.",
                "Use blue sticky traps (15/acre), apply neem seed kernel extract preventively, intercrop with onion/coriander, and avoid continuous monocropping.",
                "https://images.unsplash.com/photo-1589923188900-85dae523342b?auto=format&fit=crop&w=900&q=80"
        );

        return pestRepository.saveAll(List.of(bph, fruitBorer, bollworm, wheatAphid, lateBlight, chilliThrips));
    }

    private Pest createPest(String name, String scientificName, Crop crop, String riskLevel,
                            String symptoms, String damageInfo, String preventionMethods, String imageUrl) {
        Pest pest = new Pest();
        pest.setName(name);
        pest.setScientificName(scientificName);
        pest.setAffectedCrop(crop);
        pest.setRiskLevel(riskLevel);
        pest.setSymptoms(symptoms);
        pest.setDamageInfo(damageInfo);
        pest.setPreventionMethods(preventionMethods);
        pest.setImageUrl(imageUrl);
        return pest;
    }

    private void seedAdvisories(List<Pest> pests) {
        for (Pest pest : pests) {
            PesticideAdvisory advisory = new PesticideAdvisory();
            advisory.setCrop(pest.getAffectedCrop());
            advisory.setPest(pest);
            advisory.setVerifiedRecord(false);
            advisory.setDataStatusLabel("DEMO / UNVERIFIED — Educational Placeholder Only");
            advisory.setRegisteredProductInfo(
                    "Unverified demonstration placeholder: No specific commercial product or dosage is prescribed here. " +
                    "Verify an officially registered formulation for " + pest.getAffectedCrop().getName() +
                    " (" + pest.getName() + ") through your national agriculture registry or local extension officer."
            );
            advisory.setApplicableCropAndPest(
                    pest.getAffectedCrop().getName() + " — " + pest.getName() +
                    " (" + pest.getScientificName() + ")"
            );
            advisory.setProductLabelInstructions(
                    "Read the entire manufacturer label before opening the container. Confirm that both '" +
                    pest.getAffectedCrop().getName() + "' and '" + pest.getName() +
                    "' are explicitly listed on the approved label. Measure and mix strictly per label directions " +
                    "using calibrated equipment during calm weather (early morning or late afternoon)."
            );
            advisory.setSafetyPrecautions(
                    "Do not eat, drink, or smoke while handling or spraying. Keep children, livestock, and pollinators " +
                    "away from treated plots. Avoid spraying near water bodies or against strong wind. Wash hands and " +
                    "exposed skin thoroughly with soap and clean water immediately after application."
            );
            advisory.setProtectiveEquipment(
                    "Chemical-resistant gloves, protective goggles or face shield, long-sleeved shirt and full trousers, " +
                    "closed waterproof boots, and an approved respirator/mask as specified on the product label."
            );
            advisory.setStorageDisposalGuidance(
                    "Store in the original tightly sealed container in a locked, cool, dry, ventilated shed away from food, " +
                    "feed, and sunlight. Triple-rinse empty containers into the spray tank, puncture them to prevent reuse, " +
                    "and dispose through authorized agricultural collection centers."
            );
            advisory.setWaitingPeriodInfo(
                    "Observe the mandatory Pre-Harvest Interval (PHI) and Re-Entry Interval (REI) printed on the registered " +
                    "product label before harvesting " + pest.getAffectedCrop().getName() + " or re-entering the treated field."
            );
            advisory.setOrganicAlternativeNote(
                    "Prioritize Integrated Pest Management (IPM) first: " + pest.getPreventionMethods()
            );
            advisory.setUpdatedDate(LocalDate.now());
            advisoryRepository.save(advisory);
        }
    }

    private void seedOrganicSolutions() {
        organicRepository.saveAll(List.of(
                createOrganic("Neem Seed Kernel & Neem Oil Management", "Neem-based pest management",
                        "Botanical antifeedant and growth regulator that disrupts soft-bodied insects while sparing most beneficial pollinators.",
                        "1. Select cold-pressed neem oil or freshly crushed neem seed kernels.\n2. Emulsify evenly with mild natural soap before filling the clean sprayer.\n3. Apply in late afternoon to protect beneficial bees and avoid leaf scorch.\n4. Repeat only when pest scouting exceeds threshold levels.",
                        "Reduces aphids, whiteflies, thrips, and young caterpillars without synthetic chemical residues.",
                        "https://images.unsplash.com/photo-1518531933037-91b2f5f229cc?auto=format&fit=crop&w=900&q=80"),

                createOrganic("Aerobic Vermicompost & Farmyard Composting", "Composting",
                        "Converts crop residues and livestock manure into nutrient-rich humus teeming with beneficial microbes.",
                        "1. Layer carbon-rich dry straw with nitrogen-rich green weeds and cow dung.\n2. Maintain 50-60% moisture (feels like a wrung sponge).\n3. Turn the pile every 15 days for aeration or introduce earthworms (Eisenia fetida) in shaded beds.\n4. Harvest dark, earthy compost after 45-60 days.",
                        "Improves water retention, soil aeration, and natural crop immunity against root pathogens.",
                        "https://images.unsplash.com/photo-1585320806297-9794b3e4eeae?auto=format&fit=crop&w=900&q=80"),

                createOrganic("Multi-Season Cereal-Legume Crop Rotation", "Crop rotation",
                        "Breaks pest and soil-borne disease cycles by alternating host families across successive seasons.",
                        "1. Avoid planting the same botanical family (e.g., tomato, potato, chilli) consecutively on the same plot.\n2. Rotate cereals like Rice or Wheat with nitrogen-fixing pulses such as chickpea or green gram.\n3. Document plot history each season to guide seed planning.",
                        "Depletes overwintering pest populations, restores nitrogen naturally, and reduces fertilizer reliance.",
                        "https://images.unsplash.com/photo-1500382017468-9049fed747ef?auto=format&fit=crop&w=900&q=80"),

                createOrganic("Marigold & Pulse Intercropping System", "Intercropping",
                        "Pairs main crops with flowering or aromatic companion plants to confuse pests and attract natural predators.",
                        "1. Plant marigold border strips around Tomato or Chilli plots to attract fruit borers away from the main crop.\n2. Intercrop Cotton with short-duration pulses or coriander to shelter ladybird beetles.\n3. Inspect trap rows weekly and manage pests locally before they spread.",
                        "Lowers pest pressure by 30-50% in mixed canopies and adds secondary farm income.",
                        "https://images.unsplash.com/photo-1464226184884-fa280b87c399?auto=format&fit=crop&w=900&q=80"),

                createOrganic("Beneficial Predators & Trichogramma Biocontrol", "Biological pest control",
                        "Deploys natural insect enemies, Trichoderma fungi, and bird perches to suppress pests ecologically.",
                        "1. Install 10-12 T-shaped wooden bird perches per acre in Rice and Cotton fields.\n2. Conserve ladybird beetles, spiders, and lacewings by avoiding broad-spectrum sprays.\n3. Use extension-verified biocontrol cards (such as Trichogramma) during early egg-laying stages.",
                        "Provides self-sustaining pest suppression with zero chemical residue on produce.",
                        "https://images.unsplash.com/photo-1470071459604-3b5ec3a7fe05?auto=format&fit=crop&w=900&q=80"),

                createOrganic("Pheromone Traps, Sticky Cards & Field Sanitation", "Natural pest prevention",
                        "Physical and behavioral monitoring tools that catch adult moths and sucking insects early.",
                        "1. Place yellow sticky traps for whiteflies/aphids and blue sticky traps for thrips just above canopy height.\n2. Hang species-specific pheromone lure traps to detect bollworm and fruit borer moths early.\n3. Remove infested shoots and fallen fruits immediately from the field.",
                        "Gives early warning of outbreaks and minimizes the need for curative interventions.",
                        "https://images.unsplash.com/photo-1523348837708-15d4a09cfac2?auto=format&fit=crop&w=900&q=80"),

                createOrganic("Green Manuring & Organic Mulching", "Soil health management",
                        "Protects topsoil from erosion, moderates root temperature, and builds organic carbon rapidly.",
                        "1. Grow fast-maturing green manure crops like sunnhemp or dhaincha before main sowing and incorporate before flowering.\n2. Cover bare soil between vegetable rows with dry paddy straw or crop residue mulch.\n3. Minimize deep inversion ploughing to preserve soil fungal networks.",
                        "Boosts soil organic matter, cuts irrigation evaporation by up to 35%, and suppresses weeds naturally.",
                        "https://images.unsplash.com/photo-1416879595882-3373a0480b5b?auto=format&fit=crop&w=900&q=80")
        ));
    }

    private void seedAwarenessArticles() {
        articleRepository.saveAll(List.of(
                createArticle("Transitioning Safely Toward Organic Farming", "Organic farming awareness",
                        "A practical step-by-step roadmap for smallholders moving from chemical-heavy inputs to ecological farming.",
                        "Transitioning a farm toward organic practices works best in planned phases rather than overnight changes. Start by dedicating 20% of your acreage to compost enrichment, legume rotation, and biological pest monitoring. Track soil organic matter and pest thresholds over two seasons, gradually replacing preventative chemical sprays with Integrated Pest Management (IPM), neem botanicals, and habitat strips for beneficial insects.",
                        "FarmCare Agronomy Team", 5,
                        "https://images.unsplash.com/photo-1500937386664-56d1dfef3854?auto=format&fit=crop&w=900&q=80"),

                createArticle("Living Soils: Contour Bunding & Cover Cropping", "Soil conservation",
                        "How cover crops and organic matter prevent monsoon topsoil runoff and preserve fertility.",
                        "Healthy topsoil takes decades to form and can be lost in a single heavy storm if left bare. Planting cover crops during fallow windows shields soil aggregates from rain impact, while contour bunds slow runoff on gentle slopes. Adding well-cured compost binds mineral particles together, boosting water infiltration and protecting beneficial earthworms.",
                        "Dr. Meera Nair", 4,
                        "https://images.unsplash.com/photo-1464226184884-fa280b87c399?auto=format&fit=crop&w=900&q=80"),

                createArticle("Drop-by-Drop Efficiency: Drip & Mulch Water Conservation", "Water conservation",
                        "Combining root-zone drip lines with straw mulch saves up to 40% irrigation water in vegetables.",
                        "Overhead flooding wastes water through evaporation and encourages fungal diseases like late blight on damp leaves. Pairing drip irrigation with organic straw mulch delivers moisture directly to active roots, keeps soil cooler during afternoon heat, and reduces weed competition across Tomato, Chilli, and Potato plots.",
                        "Suresh Patel, Irrigation Specialist", 4,
                        "https://images.unsplash.com/photo-1523348837708-15d4a09cfac2?auto=format&fit=crop&w=900&q=80"),

                createArticle("Biodiversity on the Farm: Why Beneficial Insects Matter", "Sustainable agriculture",
                        "Learn to recognize friend from foe before spraying—spiders, ladybirds, and wasps are your allies.",
                        "Over 95% of insects observed in a healthy field are either harmless or actively eat crop pests. Broad-spectrum spraying wipes out ladybird beetles, hoverflies, and parasitic wasps, often causing secondary pest flare-ups days later. Preserving flowering bunds around fields provides nectar and shelter for natural defenders all season.",
                        "FarmCare Ecology Desk", 6,
                        "https://images.unsplash.com/photo-1470071459604-3b5ec3a7fe05?auto=format&fit=crop&w=900&q=80"),

                createArticle("Reading Pesticide Labels & Pre-Harvest Intervals Safely", "Pesticide safety",
                        "Essential safety habits: color codes, protective gear, drift prevention, and harvest waiting periods.",
                        "Whenever a verified chemical intervention is unavoidable, strict label compliance protects both the farmer and consumers. Always check toxicity color bands, wear chemical-resistant gloves and eye protection during mixing, never spray into wind or near streams, and strictly honor the Pre-Harvest Interval (PHI) before picking produce for market.",
                        "SafeSpray Extension Initiative", 5,
                        "https://images.unsplash.com/photo-1592982537447-7440770cbfc9?auto=format&fit=crop&w=900&q=80"),

                createArticle("Pre-Monsoon & Rabi Seasonal Preparation Checklist", "Seasonal farming tips",
                        "Key soil testing, seed selection, and drainage steps to complete before sowing begins.",
                        "Successful harvests start 3 weeks before sowing. Collect representative soil samples for pH and nutrient testing, clean field drainage channels to prevent root asphyxiation during heavy rains, source certified disease-tolerant seeds, and prepare compost beds early so organic nutrients are ready at transplanting.",
                        "FarmCare Advisory Panel", 4,
                        "https://images.unsplash.com/photo-1574323347407-f5e1ad6d020b?auto=format&fit=crop&w=900&q=80")
        ));
    }

    private void seedSampleActivity() {
        ActivityLog a1 = new ActivityLog();
        a1.setUserEmail("farmer@farmcare.org");
        a1.setDescription("Reviewed Tomato — Tomato Fruit Borer advisory safety precautions");
        a1.setCategory("Advisory");
        a1.setTargetRoute("advisory");
        a1.setTimestamp(LocalDateTime.now().minusHours(2));

        ActivityLog a2 = new ActivityLog();
        a2.setUserEmail("farmer@farmcare.org");
        a2.setDescription("Explored Neem Seed Kernel & Neem Oil Management guide");
        a2.setCategory("Organic");
        a2.setTargetRoute("organic");
        a2.setTimestamp(LocalDateTime.now().minusDays(1));

        ActivityLog a3 = new ActivityLog();
        a3.setUserEmail("farmer@farmcare.org");
        a3.setDescription("Checked Rice cultivation and water management profile");
        a3.setCategory("Crops");
        a3.setTargetRoute("crops");
        a3.setTimestamp(LocalDateTime.now().minusDays(2));

        activityRepository.saveAll(List.of(a1, a2, a3));
    }

    private OrganicSolution createOrganic(String title, String category, String summary,
                                          String steps, String benefits, String imageUrl) {
        OrganicSolution sol = new OrganicSolution();
        sol.setTitle(title);
        sol.setCategory(category);
        sol.setSummary(summary);
        sol.setImplementationSteps(steps);
        sol.setBenefits(benefits);
        sol.setImageUrl(imageUrl);
        return sol;
    }

    private AwarenessArticle createArticle(String title, String category, String summary,
                                           String content, String author, int readTime, String imageUrl) {
        AwarenessArticle article = new AwarenessArticle();
        article.setTitle(title);
        article.setCategory(category);
        article.setSummary(summary);
        article.setContent(content);
        article.setAuthor(author);
        article.setReadTimeMinutes(readTime);
        article.setPublishedDate(LocalDate.now().minusDays(3));
        article.setImageUrl(imageUrl);
        return article;
    }
}
