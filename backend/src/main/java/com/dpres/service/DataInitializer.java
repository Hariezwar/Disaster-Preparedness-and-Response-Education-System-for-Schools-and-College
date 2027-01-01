package com.dpres.service;

import com.dpres.entity.*;
import com.dpres.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepo;
    private final InstitutionRepository instRepo;
    private final UserRepository userRepo;
    private final DisasterCategoryRepository catRepo;
    private final DisasterContentRepository disasterRepo;
    private final FirstAidResourceRepository firstAidRepo;
    private final QuizRepository quizRepo;
    private final MockDrillRepository drillRepo;
    private final DrillRecordRepository drillRecordRepo;
    private final EmergencyContactRepository contactRepo;
    private final PasswordEncoder passwordEncoder;
    private final JdbcTemplate jdbcTemplate;

    public DataInitializer(RoleRepository roleRepo, InstitutionRepository instRepo, UserRepository userRepo,
                           DisasterCategoryRepository catRepo, DisasterContentRepository disasterRepo,
                           FirstAidResourceRepository firstAidRepo, QuizRepository quizRepo,
                           MockDrillRepository drillRepo, DrillRecordRepository drillRecordRepo,
                           EmergencyContactRepository contactRepo,
                           PasswordEncoder passwordEncoder, JdbcTemplate jdbcTemplate) {
        this.roleRepo = roleRepo;
        this.instRepo = instRepo;
        this.userRepo = userRepo;
        this.catRepo = catRepo;
        this.disasterRepo = disasterRepo;
        this.firstAidRepo = firstAidRepo;
        this.quizRepo = quizRepo;
        this.drillRepo = drillRepo;
        this.drillRecordRepo = drillRecordRepo;
        this.contactRepo = contactRepo;
        this.passwordEncoder = passwordEncoder;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(String... args) {
        try {
            jdbcTemplate.execute("ALTER TABLE institutions ADD COLUMN IF NOT EXISTS active BOOLEAN DEFAULT TRUE");
        } catch (Exception ignored) {}
        if (roleRepo.count() > 0) {
            seedAdditionalQuizzesIfNeeded();
            return;
        }

        Role studentRole = roleRepo.save(new Role("STUDENT"));
        Role teacherRole = roleRepo.save(new Role("TEACHER"));
        Role adminRole = roleRepo.save(new Role("ADMIN"));

        Institution inst = new Institution();
        inst.setName("National Model College of Engineering & Sciences");
        inst.setType("College");
        inst.setAddress("120 Knowledge Park Avenue");
        inst.setCity("Chennai");
        inst.setState("Tamil Nadu");
        inst.setAssemblyPoints("Main Sports Ground (North Gate), Open Auditorium Lawn (East Block)");
        inst.setEvacuationInstructions("1. Remain calm and listen to floor wardens.\n2. Use marked staircases only; NEVER use elevators.\n3. Proceed to your designated assembly point and wait for roll call.");
        inst.setSafetyTeamContacts("Chief Safety Officer: +91-98400-11223 | Campus Medical Room: Ext. 108");
        inst.setAccessibilityArrangements("Ground-floor ramps at all blocks, evacuation chairs on 1st & 2nd floors, buddy system assigned for differently-abled students.");
        inst = instRepo.save(inst);

        User admin = createUser("Dr. Rajesh Kumar", "admin@dpres.edu", "Admin@123", "+91-98400-00001", adminRole, inst, "Administration", "ADM-001", 250, 7);
        User teacher = createUser("Prof. Meenakshi Sundaram", "teacher@dpres.edu", "Teacher@123", "+91-98400-00002", teacherRole, inst, "Civil & Safety", "FAC-104", 180, 5);
        User student = createUser("Aravindh Swaminathan", "student@dpres.edu", "Student@123", "+91-98400-00003", studentRole, inst, "B.E. CSE - III Year", "21CS042", 120, 4);

        DisasterCategory geo = catRepo.save(new DisasterCategory("Geological", "நிலவியல் பேரிடர்கள்", "Earthquakes, landslides, and ground movements"));
        DisasterCategory hydro = catRepo.save(new DisasterCategory("Hydrological", "நீரியல் பேரிடர்கள்", "Floods and tsunamis"));
        DisasterCategory meteo = catRepo.save(new DisasterCategory("Meteorological", "வானிலை பேரிடர்கள்", "Cyclones and severe storms"));
        DisasterCategory tech = catRepo.save(new DisasterCategory("Fire & Industrial", "தீ மற்றும் தொழிற்சாலை விபத்துகள்", "Fire accidents and chemical hazards"));

        DisasterContent eq = createDisaster(geo, "Earthquake Preparedness", "நிலநடுக்கம் முன்னெச்சரிக்கை", "earthquake",
                "Sudden shaking of the ground caused by seismic waves from tectonic plate movement.",
                "புவியின் மேலோட்டில் ஏற்படும் திடீர் அதிர்வுகளால் நிலநடுக்கம் உண்டாகிறது.",
                "Tectonic plate shifts, fault line ruptures, volcanic activity.",
                "Usually occurs without warning; foreshocks or animal restlessness may precede.",
                "Building collapse, falling debris, fires from ruptured gas lines, power outages.",
                "Secure heavy furniture to walls, retrofit buildings, identify safe spots under sturdy desks.",
                "Prepare an emergency kit, know utility shut-off valves, practice Drop-Cover-Hold On.",
                "DROP to your hands and knees, COVER your head and neck under a sturdy table, HOLD ON until shaking stops. Stay away from glass.",
                "Evacuate carefully using stairs, check for injuries, expect aftershocks, avoid damaged buildings.",
                "Never use elevators during or after an earthquake. Stay away from windows and tall bookshelves.",
                "https://www.youtube.com/embed/BLEPakj1YTY");

        DisasterContent flood = createDisaster(hydro, "Flood Safety & Response", "வெள்ளப் பாதுகாப்பு", "flood",
                "Overflow of water onto normally dry land due to heavy rainfall, dam release, or river overflow.",
                "அதிக மழை அல்லது ஆறுகள் பெருக்கெடுப்பதால் ஏற்படும் நீர்ப்பெருக்கு.",
                "Prolonged heavy rain, cyclone storm surge, blocked drainage, dam failure.",
                "Rising water levels, official IMD/NDMA flood alerts, muddy water flow.",
                "Drowning, waterborne diseases, electrical hazards, property and infrastructure damage.",
                "Clear campus drains, elevate electrical panels, store important records on upper floors.",
                "Keep emergency kit ready, charge phones, know higher-ground evacuation routes.",
                "Move to higher ground immediately. Do NOT walk, swim, or drive through moving floodwater.",
                "Boil drinking water, avoid downed power lines, disinfect flooded areas before re-entry.",
                "Just 6 inches of moving water can knock you down; 12 inches can carry away a vehicle.",
                "https://www.youtube.com/embed/43M5mZuzHF8");

        DisasterContent cyclone = createDisaster(meteo, "Cyclone Preparedness", "புயல் முன்னெச்சரிக்கை", "cyclone",
                "Intense circular storm system originating over warm tropical oceans with high winds and heavy rain.",
                "வெப்பமண்டல கடல்களில் உருவாகும் அதிவேக காற்று மற்றும் கனமழை புயல்.",
                "Warm ocean temperatures, low atmospheric pressure, high humidity.",
                "IMD cyclone bulletins, dropping barometric pressure, strong gusty winds.",
                "Roof blow-off, uprooted trees, power blackouts, coastal storm surge.",
                "Trim weak tree branches, reinforce windows/shutters, stock 3 days of food and water.",
                "Follow official IMD warnings, move to designated cyclone shelters if advised, secure loose objects.",
                "Stay indoors away from windows, switch off main power if flooding starts, listen to battery radio.",
                "Wait for official all-clear, watch for fallen power lines and sharp debris.",
                "Never go outside during the calm 'eye' of the cyclone—winds will resume violently.",
                "https://www.youtube.com/embed/FxF8f9R3a9E");

        DisasterContent tsunami = createDisaster(hydro, "Tsunami Awareness", "சுனாமி விழிப்புணர்வு", "tsunami",
                "Series of giant ocean waves caused by underwater earthquakes, volcanic eruptions, or landslides.",
                "கடலுக்கடியில் ஏற்படும் நிலநடுக்கத்தால் உருவாகும் ராட்சத அலைகள்.",
                "Undersea earthquakes, submarine landslides, volcanic eruptions.",
                "Strong coastal earthquake, sudden unusual ocean recession (water pulling back), loud ocean roar.",
                "Catastrophic coastal flooding, destruction of buildings, loss of life.",
                "Know coastal evacuation routes, participate in coastal community drills.",
                "Identify high ground at least 30 meters above sea level or 3 km inland.",
                "Move immediately to higher ground or inland. Do NOT wait for an official siren if you feel a strong quake.",
                "Stay on high ground until officials declare it safe; tsunami waves arrive in multiple surges.",
                "Never go to the beach to watch a tsunami—if you can see the wave, you are too close.",
                "https://www.youtube.com/embed/Wx9vPv-T51I");

        DisasterContent fire = createDisaster(tech, "Fire Accident & Evacuation", "தீ விபத்து மற்றும் வெளியேற்றம்", "fire",
                "Uncontrolled combustion in buildings, laboratories, or electrical systems.",
                "கட்டிடங்கள் அல்லது ஆய்வகங்களில் ஏற்படும் எதிர்பாராத தீ விபத்து.",
                "Electrical short circuits, lab chemical mishaps, unattended heating equipment.",
                "Smoke, burning smell, fire alarm activation, visible flames.",
                "Burns, smoke inhalation, structural damage, panic-related injuries.",
                "Maintain fire extinguishers, keep corridors clear, inspect electrical wiring regularly.",
                "Know two exits from every room, learn PASS method for extinguishers (Pull, Aim, Squeeze, Sweep).",
                "Raise the alarm, evacuate via nearest safe exit, stay low under smoke, NEVER use elevators.",
                "Assemble at the designated muster point, report missing persons, do not re-enter.",
                "If clothes catch fire: STOP, DROP, and ROLL.",
                "https://www.youtube.com/embed/g9-0Y2m6h1Q");

        DisasterContent landslide = createDisaster(geo, "Landslide Safety", "நிலச்சரிவு பாதுகாப்பு", "landslide",
                "Downward movement of rock, soil, and debris on sloped terrain.",
                "மலைப்பகுதிகளில் மண் மற்றும் பாறைகள் சரிந்து விழும் பேரிடர்.",
                "Heavy rainfall, earthquakes, deforestation, unplanned slope excavation.",
                "Cracks in ground/walls, tilting trees/poles, muddy spring water, rumbling sounds.",
                "Burial of roads/buildings, blocked rivers, infrastructure collapse.",
                "Plant deep-rooted vegetation on slopes, build retaining walls and proper drainage.",
                "Monitor weather advisories in hilly areas, identify safe evacuation paths.",
                "Move quickly away from the path of the landslide to stable high ground; curl into a ball if escape is impossible.",
                "Stay away from the slide area due to risk of secondary slides, check for injured persons.",
                "Report broken utility lines and damaged roadways to authorities immediately.",
                "https://www.youtube.com/embed/mknStAMia0Q");

        DisasterContent chem = createDisaster(tech, "Industrial & Chemical Accidents", "தொழிற்சாலை மற்றும் இரசாயன விபத்துகள்", "chemical",
                "Accidental release of toxic gases, hazardous chemicals, or industrial explosions.",
                "நச்சு வாயுக்கள் அல்லது ஆபத்தான இரசாயனங்கள் கசிவதால் ஏற்படும் விபத்து.",
                "Equipment failure, human error, improper chemical storage, transport accidents.",
                "Unusual chemical odor, irritation in eyes/throat, visible gas cloud, facility sirens.",
                "Respiratory distress, chemical burns, environmental contamination.",
                "Follow lab/industrial safety protocols, label all chemicals, maintain ventilation.",
                "Know campus hazmat procedures, keep emergency eyewash and first-aid kits accessible.",
                "Move upwind/crosswind away from the leak, cover nose/mouth with wet cloth, shelter-in-place if advised.",
                "Follow decontamination instructions, seek medical checkup even if symptoms are mild.",
                "Never touch unknown spilled substances or enter restricted hazard zones.",
                "https://www.youtube.com/embed/43M5mZuzHF8");

        // First-Aid Resources
        createFirstAid("Minor Wound Care", "சிறிய காயம் பராமரிப்பு", "Wounds",
                "Wash hands, clean wound gently with clean running water, apply antiseptic, and cover with a sterile bandage.",
                "கைகளைக் கழுவி, சுத்தமான நீரில் காயத்தைக் கழுவி, கிருமிநாசினி தடவி சுத்தமான கட்டு போடவும்.",
                "Do not apply unverified home remedies like toothpaste or mud.", "bi-bandaid");
        createFirstAid("Burn Safety Awareness", "தீக்காயப் பாதுகாப்பு", "Burns",
                "Cool the burn under cool (not ice-cold) running water for 10-20 minutes. Cover loosely with sterile non-stick gauze.",
                "தீக்காயத்தை 10-20 நிமிடங்கள் குளிர்ந்த நீரில் காட்டவும். சுத்தமான துணியால் மூடவும்.",
                "Do not pop blisters, apply ice directly, or use butter/oil.", "bi-fire");
        createFirstAid("Bleeding Response", "இரத்தப்போக்கு முதலுதவி", "Bleeding",
                "Apply firm, direct pressure using a clean cloth or sterile pad. Elevate the injured limb if possible.",
                "சுத்தமான துணியால் காயத்தின் மீது நேரடியாக அழுத்தம் கொடுக்கவும்.",
                "Do not remove soaked cloths; add more layers on top and seek medical help.", "bi-droplet-fill");
        createFirstAid("Fracture Precautions", "எலும்பு முறிவு முன்னெச்சரிக்கை", "Fractures",
                "Immobilize the injured area using a splint or sling. Keep the person still and comfortable until medical help arrives.",
                "பாதிக்கப்பட்ட பகுதியை அசைக்காமல் நிலையாக வைக்கவும்.",
                "Do not attempt to realign or push back a broken bone.", "bi-shield-plus");
        createFirstAid("CPR Awareness", "சி.பி.ஆர் விழிப்புணர்வு", "Cardiac",
                "Check responsiveness, call 108/112 immediately, and if trained, begin chest compressions (100-120/min) at the center of the chest.",
                "உடனடியாக 108-க்கு அழைக்கவும். பயிற்சி பெற்றவர்கள் மார்பு அழுத்தம் (CPR) வழங்கவும்.",
                "Educational awareness only: always call emergency medical services immediately.", "bi-heart-pulse");

        // Quizzes
        createSampleQuiz(eq, "Earthquake Safety Assessment", "நிலநடுக்க பாதுகாப்புத் தேர்வு", "EASY", teacher,
                "What is the recommended immediate action during an earthquake?",
                "Run outside immediately", false,
                "Drop, Cover, and Hold On", true,
                "Use the elevator to reach the ground floor", false,
                "Stand next to glass windows", false,
                "Drop, Cover, and Hold On protects you from falling debris.",
                "Where should you assemble after evacuating a school or college building?",
                "In the basement", false,
                "At the designated open assembly point", true,
                "Inside a parked car", false,
                "Near electric poles", false,
                "Open assembly points keep everyone safe from aftershocks and falling structures.");

        createSampleQuiz(fire, "Fire & Evacuation Quiz", "தீ விபத்து மற்றும் வெளியேற்றத் தேர்வு", "MEDIUM", teacher,
                "What does PASS stand for when using a fire extinguisher?",
                "Pull, Aim, Squeeze, Sweep", true,
                "Push, Alert, Spray, Stop", false,
                "Point, Activate, Stand, Secure", false,
                "Pull, Alert, Squeeze, Step", false,
                "PASS = Pull the pin, Aim at the base, Squeeze the handle, Sweep side to side.",
                "Why should elevators NEVER be used during a fire?",
                "They are too slow", false,
                "Power may fail and shafts can fill with smoke", true,
                "They are reserved for teachers only", false,
                "They only go up", false,
                "Elevators can trap occupants if power fails or fill with toxic smoke.");

        // Mock Drills
        MockDrill drill1 = new MockDrill();
        drill1.setTitle("Campus-Wide Earthquake Evacuation Drill");
        drill1.setDisaster(eq);
        drill1.setScheduledAt(LocalDateTime.now().plusDays(5).withHour(10).withMinute(30));
        drill1.setTargetGroup("All B.E. & B.Sc. Departments");
        drill1.setDescription("Scheduled Drop-Cover-Hold On followed by orderly evacuation to North Gate Sports Ground.");
        drill1.setStatus("SCHEDULED");
        drill1.setCreatedBy(teacher);
        drillRepo.save(drill1);

        MockDrill drill2 = new MockDrill();
        drill2.setTitle("Chemistry Lab Fire Evacuation Drill");
        drill2.setDisaster(fire);
        drill2.setScheduledAt(LocalDateTime.now().minusDays(10).withHour(14).withMinute(0));
        drill2.setTargetGroup("Science Block & Laboratories");
        drill2.setDescription("Simulated fire alarm in Chemistry Lab 2 with extinguisher demonstration.");
        drill2.setStatus("COMPLETED");
        drill2.setCreatedBy(admin);
        drill2 = drillRepo.save(drill2);

        DrillRecord rec = new DrillRecord();
        rec.setDrill(drill2);
        rec.setParticipantsCount(340);
        rec.setEvacuationTimeMinutes(4.2);
        rec.setObservations("Students evacuated calmly via East Staircase. Lab power was shut off within 45 seconds.");
        rec.setImprovementAreas("Install clearer illuminated EXIT signs near the rear lab corridor.");
        rec.setRecordedBy(teacher);
        drillRecordRepo.save(rec);

        // Emergency Contacts
        createContact(inst, "National Emergency Number", "112", "NATIONAL", "All-in-one emergency helpline (India)");
        createContact(inst, "Fire & Rescue Services", "101", "FIRE", "24x7 Fire Brigade & Rescue");
        createContact(inst, "Ambulance & Medical Emergency", "108", "AMBULANCE", "Emergency Medical Response");
        createContact(inst, "Police Control Room", "100", "POLICE", "Law & Order Emergency");
        createContact(inst, "NDMA Disaster Helpline", "1078", "NATIONAL", "National Disaster Management Authority");
        createContact(inst, "Campus Safety & Medical Room", "+91-98400-11223", "INSTITUTIONAL", "24x7 Campus Security & First-Aid");

        seedAdditionalQuizzesIfNeeded();
    }

    private void seedAdditionalQuizzesIfNeeded() {
        if (quizRepo.count() >= 6) return;
        User teacher = userRepo.findByEmail("teacher@dpres.edu").orElse(null);

        createScenarioQuiz("Flood Campus Safety Assessment", "வெள்ளப் பாதுகாப்புத் தேர்வு", "Flood", "MEDIUM", 10, 60.0, teacher, new String[][]{
                {"Heavy rainfall causes fast-moving floodwater to enter the campus road. What should you do?",
                        "Walk through the moving water", "Move to a safer elevated location and follow official instructions", "Drive through the flooded road", "Stand near the drainage area", "B",
                        "Just 6 inches of fast-moving water can knock you down; always move to higher ground."},
                {"Water begins entering the ground-floor computer lab. What is the first safety precaution?",
                        "Turn off main electrical power if safe to do so", "Unplug computers while standing in water", "Keep all systems running", "Lock the doors from inside", "A",
                        "Water and electricity are lethal; disconnect main power before water reaches outlets."},
                {"After floodwaters recede from the school campus, what should you do before drinking tap water?",
                        "Drink it immediately if it looks clear", "Boil or disinfect water until authorities declare it safe", "Mix it with juice", "Use rainwater from puddles", "B",
                        "Floodwater often contaminates municipal water supplies with sewage and bacteria."},
                {"You see a downed power line lying in a puddle near the college gate. What should you do?",
                        "Step over it carefully", "Stay far away and report it immediately to authorities", "Push it aside with a wooden stick", "Drive over it quickly", "B",
                        "Downed power lines can energize standing water; keep a safe distance and alert authorities."},
                {"Which emergency kit item is essential during a prolonged campus flood?",
                        "Heavy textbooks", "3-day supply of clean drinking water and dry food", "Desktop computer", "Glass bottles", "B",
                        "Clean drinking water and non-perishable food are critical when supply lines are cut."}
        });

        createScenarioQuiz("Cyclone & Tsunami Readiness Quiz", "புயல் மற்றும் சுனாமி விழிப்புணர்வு", "Cyclone", "MEDIUM", 10, 60.0, teacher, new String[][]{
                {"An IMD Red Alert is issued for a severe cyclone in your coastal district. What should your college do?",
                        "Continue outdoor sports", "Suspend classes and move students to designated safe shelters", "Open all windows to let wind pass", "Go to the beach to observe waves", "B",
                        "Following official IMD warnings and moving to safe shelters saves lives."},
                {"During a cyclone, the wind suddenly stops and the sky clears. What does this mean?",
                        "The cyclone is completely over", "You are in the calm 'eye' of the cyclone; violent winds will resume", "It is safe to go home", "A tsunami is impossible", "B",
                        "Never go outside during the calm eye of a cyclone—the other side of the eyewall brings severe winds."},
                {"You are at a coastal school and feel a strong earthquake followed by the ocean suddenly pulling back. What should you do?",
                        "Walk onto the exposed seabed to collect shells", "Evacuate immediately to high ground (30m+ or 3km inland)", "Wait 30 minutes for a siren", "Film the ocean on your phone", "B",
                        "Sudden ocean recession after an earthquake is a natural tsunami warning sign; move to high ground immediately."},
                {"When evacuating for a tsunami, how long should you stay on high ground?",
                        "10 minutes", "Until officials declare an all-clear, as tsunamis arrive in multiple waves", "Until the first wave passes", "5 minutes", "B",
                        "Tsunami waves arrive in a series of surges; later waves can be larger than the first."},
                {"Which item helps you receive official updates during a cyclone power blackout?",
                        "Wi-Fi router", "Battery-powered or hand-crank radio", "Electric kettle", "Television", "B",
                        "A battery-powered radio works even when power and cellular networks fail."}
        });

        createScenarioQuiz("Landslide & Industrial Hazard Quiz", "நிலச்சரிவு மற்றும் தொழிற்சாலை விபத்து", "Industrial", "HARD", 10, 60.0, teacher, new String[][]{
                {"In a hilly campus, you notice new cracks in the ground, tilting trees, and muddy spring water. What does this indicate?",
                        "Normal seasonal change", "Imminent landslide warning signs", "Earthquake aftershock", "Good soil fertility", "B",
                        "Ground cracks, tilting poles/trees, and muddy water are classic landslide warning signs."},
                {"A chemical gas leak occurs in an industrial unit near your college, and you smell a sharp, irritating odor. Which direction should you evacuate?",
                        "Downwind with the breeze", "Upwind or crosswind away from the leak source", "Into the basement", "Towards the chemical plant", "B",
                        "Moving upwind or crosswind keeps you out of the drifting toxic plume."},
                {"If you are advised to 'shelter-in-place' during a chemical release, what should you do?",
                        "Open all windows for fresh air", "Close all doors/windows, turn off AC/fans, and seal gaps with wet cloth", "Stand on the rooftop", "Run outside without a mask", "B",
                        "Sealing the room and turning off ventilation prevents toxic gas from entering."},
                {"During a landslide, escape to high ground is impossible and debris is approaching. What should you do?",
                        "Stand straight against a glass wall", "Curl into a tight ball and protect your head", "Run downhill", "Lie flat in a ditch", "B",
                        "Curling into a tight ball and protecting your head reduces fatal impact injuries."},
                {"What is the single most important rule when dealing with unknown spilled chemicals in a college lab?",
                        "Smell it to identify it", "Never touch it; evacuate the area and alert the lab safety officer", "Wash it down the sink", "Cover it with paper", "B",
                        "Unknown chemicals can be corrosive, toxic, or reactive; evacuate and notify trained personnel."}
        });
    }

    private void createScenarioQuiz(String title, String titleTa, String categoryName, String diff, int mins, double passPct, User creator, String[][] qData) {
        Quiz quiz = new Quiz();
        quiz.setTitle(title);
        quiz.setTitleTa(titleTa);
        quiz.setCategoryName(categoryName);
        quiz.setDifficulty(diff);
        quiz.setTimeLimitMinutes(mins);
        quiz.setPassingPercentage(passPct);
        quiz.setCreatedBy(creator);
        quiz.setDescription("Real-life scenario-based assessment for " + categoryName + " preparedness.");

        List<QuizQuestion> questions = new java.util.ArrayList<>();
        for (String[] row : qData) {
            QuizQuestion q = new QuizQuestion();
            q.setQuiz(quiz);
            q.setQuestionText(row[0]);
            q.setExplanation(row[6]);
            q.setMarks(1);
            String correctLetter = row[5];
            q.setOptions(List.of(
                    makeOpt(q, row[1], "A".equals(correctLetter)),
                    makeOpt(q, row[2], "B".equals(correctLetter)),
                    makeOpt(q, row[3], "C".equals(correctLetter)),
                    makeOpt(q, row[4], "D".equals(correctLetter))
            ));
            questions.add(q);
        }
        quiz.setQuestions(questions);
        quizRepo.save(quiz);
    }

    private User createUser(String name, String email, String rawPass, String phone, Role role, Institution inst, String dept, String rollId, int pts, int streak) {
        User u = new User();
        u.setFullName(name);
        u.setEmail(email);
        u.setPasswordHash(passwordEncoder.encode(rawPass));
        u.setPhone(phone);
        u.setRole(role);
        u.setInstitution(inst);
        u.setDepartmentOrGrade(dept);
        u.setRollOrEmployeeId(rollId);
        u.setPoints(pts);
        u.setStreakDays(streak);
        return userRepo.save(u);
    }

    private DisasterContent createDisaster(DisasterCategory cat, String title, String titleTa, String slug,
                                           String summary, String summaryTa, String causes, String warning,
                                           String effects, String preventive, String before, String during,
                                           String after, String tips, String videoUrl) {
        DisasterContent d = new DisasterContent();
        d.setCategory(cat);
        d.setTitle(title);
        d.setTitleTa(titleTa);
        d.setSlug(slug);
        d.setSummary(summary);
        d.setSummaryTa(summaryTa);
        d.setCauses(causes);
        d.setWarningSigns(warning);
        d.setPossibleEffects(effects);
        d.setPreventiveMeasures(preventive);
        d.setBeforePrecautions(before);
        d.setDuringInstructions(during);
        d.setAfterPrecautions(after);
        d.setSafetyTips(tips);
        d.setVideoUrl(videoUrl);
        d.setReviewedBy("NDMA & Campus Safety Committee");
        return disasterRepo.save(d);
    }

    private void createFirstAid(String title, String titleTa, String cat, String steps, String stepsTa, String doNot, String icon) {
        FirstAidResource f = new FirstAidResource();
        f.setTitle(title);
        f.setTitleTa(titleTa);
        f.setCategory(cat);
        f.setSummary(steps);
        f.setSteps(steps);
        f.setStepsTa(stepsTa);
        f.setDoNotDo(doNot);
        f.setIconClass(icon);
        firstAidRepo.save(f);
    }

    private void createSampleQuiz(DisasterContent disaster, String title, String titleTa, String diff, User creator,
                                  String q1Text, String o1a, boolean c1a, String o1b, boolean c1b, String o1c, boolean c1c, String o1d, boolean c1d, String exp1,
                                  String q2Text, String o2a, boolean c2a, String o2b, boolean c2b, String o2c, boolean c2c, String o2d, boolean c2d, String exp2) {
        Quiz quiz = new Quiz();
        quiz.setDisaster(disaster);
        quiz.setTitle(title);
        quiz.setTitleTa(titleTa);
        quiz.setDifficulty(diff);
        quiz.setCategoryName(disaster.getSlug().equals("fire") ? "Fire" : "Earthquake");
        quiz.setCreatedBy(creator);
        quiz.setDescription("Test your preparedness knowledge for " + disaster.getTitle());

        QuizQuestion q1 = new QuizQuestion();
        q1.setQuiz(quiz);
        q1.setQuestionText(q1Text);
        q1.setExplanation(exp1);
        q1.setOptions(List.of(
                makeOpt(q1, o1a, c1a), makeOpt(q1, o1b, c1b), makeOpt(q1, o1c, c1c), makeOpt(q1, o1d, c1d)
        ));

        QuizQuestion q2 = new QuizQuestion();
        q2.setQuiz(quiz);
        q2.setQuestionText(q2Text);
        q2.setExplanation(exp2);
        q2.setOptions(List.of(
                makeOpt(q2, o2a, c2a), makeOpt(q2, o2b, c2b), makeOpt(q2, o2c, c2c), makeOpt(q2, o2d, c2d)
        ));

        quiz.setQuestions(List.of(q1, q2));
        quizRepo.save(quiz);
    }

    private QuizOption makeOpt(QuizQuestion q, String text, boolean correct) {
        QuizOption o = new QuizOption();
        o.setQuestion(q);
        o.setOptionText(text);
        o.setCorrect(correct);
        return o;
    }

    private void createContact(Institution inst, String name, String phone, String cat, String desc) {
        EmergencyContact c = new EmergencyContact();
        c.setInstitution(inst);
        c.setName(name);
        c.setPhoneNumber(phone);
        c.setCategory(cat);
        c.setDescription(desc);
        contactRepo.save(c);
    }
}
