package com.studysync.config;

import com.studysync.model.*;
import com.studysync.repository.*;
import com.studysync.service.AuthService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final QuizRepository quizRepository;
    private final QuizAttemptRepository attemptRepository;
    private final QuizAnswerRepository answerRepository;
    private final com.studysync.repository.ResumeRepository resumeRepository;
    private final NotificationRepository notificationRepository;
    private final AuthService authService;
    private final com.studysync.repository.StudentProfileRepository profileRepository;
    private final com.fasterxml.jackson.databind.ObjectMapper objectMapper;
    private final Environment environment;

    @Value("${studysync.seed-quizzes.enabled:true}")
    private boolean seedQuizzesEnabled;

    @Value("${studysync.demo-data.enabled:false}")
    private boolean demoDataEnabled;

    @Value("${studysync.demo.student.email:}")
    private String demoStudentEmail;

    @Value("${studysync.demo.student.password:}")
    private String demoStudentPassword;

    @Value("${studysync.demo.admin.email:}")
    private String demoAdminEmail;

    @Value("${studysync.demo.admin.password:}")
    private String demoAdminPassword;

    public DataInitializer(
            UserRepository userRepository,
            QuizRepository quizRepository,
            QuizAttemptRepository attemptRepository,
            QuizAnswerRepository answerRepository,
            com.studysync.repository.ResumeRepository resumeRepository,
            NotificationRepository notificationRepository,
            AuthService authService,
            com.studysync.repository.StudentProfileRepository profileRepository,
            com.fasterxml.jackson.databind.ObjectMapper objectMapper,
            Environment environment
    ) {
        this.userRepository = userRepository;
        this.quizRepository = quizRepository;
        this.attemptRepository = attemptRepository;
        this.answerRepository = answerRepository;
        this.resumeRepository = resumeRepository;
        this.notificationRepository = notificationRepository;
        this.authService = authService;
        this.profileRepository = profileRepository;
        this.objectMapper = objectMapper;
        this.environment = environment;
    }

    private boolean isProductionProfile() {
        return Arrays.stream(environment.getActiveProfiles())
                .anyMatch(p -> "prod".equalsIgnoreCase(p) || "production".equalsIgnoreCase(p));
    }

    @Override
    @Transactional
    public void run(String... args) {
        User demoStudent = null;

        // 1. Seed demo accounts ONLY when explicitly enabled outside production profiles
        if (demoDataEnabled) {
            if (isProductionProfile()) {
                log.warn("Demo data seeding is disabled in production profiles.");
            } else {
                demoStudent = seedDemoStudent();
                seedDemoAdmin();
            }
        }

        // Preserve the two demo notifications when a demo student account is seeded.
        if (demoStudent != null && notificationRepository.countByUserId(demoStudent.getId()) == 0) {
            notificationRepository.save(new Notification(demoStudent, "Study Goal Reminder",
                    "You are 2 hours away from hitting your weekly target!", "/goals"));
            notificationRepository.save(new Notification(demoStudent, "Task Completed",
                    "Data Structures Assignment marked as finished.", "/tasks"));
        }

        // Seed comprehensive Student Profile for the demo student if none exists
        if (demoStudent != null && profileRepository.findByUserId(demoStudent.getId()).isEmpty()) {
            try {
                com.studysync.model.StudentProfile sp = new com.studysync.model.StudentProfile(demoStudent);
                sp.setHeadline("Computer Science Undergraduate & Full-Stack Developer");
                sp.setPhone("+91 98765 43210");
                sp.setLocation("Pune, Maharashtra, India");
                sp.setCareerObjective("Passionate and results-driven Computer Science student seeking a Software Engineering Internship to apply full-stack development, distributed systems architecture, and algorithmic skills.");
                sp.setProfessionalSummary("Computer Science undergraduate with hands-on expertise building enterprise full-stack web applications using Java Spring Boot, React, and MySQL. Proven track record of architecting scalable productivity tools and excelling in collegiate hackathons.");
                sp.setLinkedin("https://linkedin.com/in/riya-shrivastava");
                sp.setGithub("https://github.com/riya-shrivastava");
                sp.setPortfolio("https://riyashrivastava.dev");

                java.util.List<com.studysync.dto.EducationItemDTO> eduList = java.util.List.of(
                    new com.studysync.dto.EducationItemDTO(
                        "edu-1",
                        "Bachelor of Technology in Computer Science & Engineering",
                        "National Institute of Technology",
                        "Computer Science & Engineering",
                        "4th Year / 7th Semester",
                        "Pune, India",
                        "Aug 2022",
                        "May 2026",
                        "8.9 / 10.0 CGPA",
                        "Relevant Coursework: Data Structures & Algorithms, Database Management Systems, Operating Systems, Computer Networks, Software Engineering, Cloud Computing."
                    ),
                    new com.studysync.dto.EducationItemDTO(
                        "edu-2",
                        "Senior Secondary Certificate (Class XII - CBSE)",
                        "Delhi Public School",
                        "Science & Computer Science",
                        "Completed",
                        "Pune, India",
                        "Apr 2020",
                        "Mar 2022",
                        "94.6%",
                        "Major in Physics, Chemistry, Mathematics, and Computer Science with Python."
                    )
                );
                sp.setEducationJson(objectMapper.writeValueAsString(eduList));

                com.studysync.dto.TechnicalSkillsDTO tech = new com.studysync.dto.TechnicalSkillsDTO(
                    java.util.List.of("Java", "JavaScript (ES6+)", "TypeScript", "SQL", "Python", "C++"),
                    java.util.List.of("React", "Spring Boot", "Spring Data JPA", "Tailwind CSS", "Node.js", "Hibernate"),
                    java.util.List.of("Git", "GitHub", "Docker", "Postman", "Maven", "Vite", "IntelliJ IDEA", "VS Code"),
                    java.util.List.of("MySQL", "PostgreSQL", "MongoDB", "H2 Database"),
                    java.util.List.of("RESTful APIs", "Microservices", "JWT Security", "CI/CD")
                );
                sp.setTechnicalSkillsJson(objectMapper.writeValueAsString(tech));

                java.util.List<String> soft = java.util.List.of(
                    "Analytical Problem Solving",
                    "Cross-functional Team Collaboration",
                    "Agile & Scrum Methodologies",
                    "Technical Communication",
                    "Time Management & Leadership"
                );
                sp.setSoftSkillsJson(objectMapper.writeValueAsString(soft));

                java.util.List<com.studysync.dto.ProjectItemDTO> projList = java.util.List.of(
                    new com.studysync.dto.ProjectItemDTO(
                        "proj-1",
                        "StudySync — Full-Stack Academic Management Platform",
                        "React, Vite, Java Spring Boot, MySQL, Spring Data JPA, Tailwind CSS",
                        "https://github.com/riya-shrivastava/StudySync",
                        "Aug 2026",
                        "Present",
                        java.util.List.of(
                            "Engineered an end-to-end student study productivity platform featuring a secure Quiz Center with server-side scoring, countdown timer, and detailed analytics.",
                            "Built robust RESTful APIs in Spring Boot with JPA transactional boundaries, ownership validation, and sub-100ms response times.",
                            "Crafted an intuitive, responsive dashboard UI with dark/light themes, Tailwind CSS design system, and accessible component library."
                        )
                    ),
                    new com.studysync.dto.ProjectItemDTO(
                        "proj-2",
                        "CampusVibe — University Social & Event Hub",
                        "React, Node.js, Express, PostgreSQL, Socket.io, Tailwind CSS",
                        "https://github.com/riya-shrivastava/CampusVibe",
                        "Jan 2026",
                        "May 2026",
                        java.util.List.of(
                            "Developed a real-time event aggregation platform for 5,000+ campus students with instant push notifications and interactive club calendars.",
                            "Integrated WebSocket channels for low-latency live discussions and peer-to-peer campus ride sharing.",
                            "Implemented Google OAuth 2.0 authentication and role-based access control for club heads and student attendees."
                        )
                    )
                );
                // enrich with extra fields
                projList.get(0).setDescription("Full-stack academic management and productivity web application.");
                projList.get(0).setProblemStatement("Students struggle to balance study schedules, quiz preparation, and resume building across disconnected platforms.");
                projList.get(0).setRole("Lead Full-Stack Engineer");
                projList.get(0).setGithubUrl("https://github.com/riya-shrivastava/StudySync");
                projList.get(0).setLiveDemoUrl("http://localhost:5173");

                projList.get(1).setDescription("University community social platform with real-time notifications.");
                projList.get(1).setProblemStatement("Campus event information was scattered across fragmented chat groups and bulletin boards.");
                projList.get(1).setRole("Frontend Architect & WebSocket Developer");
                projList.get(1).setGithubUrl("https://github.com/riya-shrivastava/CampusVibe");

                sp.setProjectsJson(objectMapper.writeValueAsString(projList));

                java.util.List<com.studysync.dto.ExperienceItemDTO> expList = java.util.List.of(
                    new com.studysync.dto.ExperienceItemDTO(
                        "exp-1",
                        "Software Engineering Intern",
                        "TechInnovate Solutions Pvt. Ltd.",
                        "Pune, India (Hybrid)",
                        "Jun 2025",
                        "Aug 2025",
                        false,
                        java.util.List.of(
                            "Contributed to core microservices in Spring Boot, reducing API latency by 24% through optimized Redis query caching.",
                            "Authored automated integration test suites achieving 88% code coverage using JUnit 5 and Mockito.",
                            "Collaborated in bi-weekly Agile sprints, participating in code reviews and CI/CD deployment pipelines."
                        )
                    )
                );
                sp.setExperienceJson(objectMapper.writeValueAsString(expList));

                java.util.List<com.studysync.dto.CertificationItemDTO> certList = java.util.List.of(
                    new com.studysync.dto.CertificationItemDTO(
                        "cert-1",
                        "AWS Certified Cloud Practitioner",
                        "Amazon Web Services",
                        "Jul 2025",
                        "AWS-CLF-892341",
                        "https://aws.amazon.com/verification"
                    ),
                    new com.studysync.dto.CertificationItemDTO(
                        "cert-2",
                        "Oracle Certified Associate, Java SE 8 Programmer",
                        "Oracle University",
                        "Dec 2024",
                        "OCA-JAVA-77492",
                        "https://catalog-education.oracle.com"
                    )
                );
                sp.setCertificationsJson(objectMapper.writeValueAsString(certList));

                java.util.List<com.studysync.dto.ProfileAchievementDTO> achList = java.util.List.of(
                    new com.studysync.dto.ProfileAchievementDTO(
                        "ach-1",
                        "Smart India Hackathon 2025 Finalist",
                        "Hackathon",
                        "Ministry of Education, Govt of India",
                        "Dec 2025",
                        "Ranked in top 5 teams nationally out of 1,200+ entries for developing an AI-driven automated timetable optimization platform."
                    ),
                    new com.studysync.dto.ProfileAchievementDTO(
                        "ach-2",
                        "Academic Excellence Award (Dean's List)",
                        "Academic",
                        "National Institute of Technology",
                        "May 2025",
                        "Awarded consecutive Dean's Honor Roll for maintaining top 5% academic standing across sophomore and junior years."
                    )
                );
                sp.setAchievementsJson(objectMapper.writeValueAsString(achList));

                profileRepository.save(sp);
            } catch (Exception ex) {
                log.warn("Could not seed default student profile: {}", ex.getMessage());
            }
        }

        // 2. Seed sample reference quizzes if enabled and empty
        if (seedQuizzesEnabled && quizRepository.count() == 0) {
            log.info("Seeding academic sample quizzes into database...");

            // Quiz 1: Data Structures
            Quiz dsaQuiz = new Quiz(
                    "Data Structures & Algorithms Fundamentals",
                    "Test your understanding of Arrays, Linked Lists, Trees, Stacks, and Algorithm Big-O complexities.",
                    "Data Structures",
                    "Medium",
                    10,
                    true
            );

            QuizQuestion q1 = new QuizQuestion("What is the worst-case time complexity of searching for an element in an unsorted Singly Linked List of n elements?", 1,
                    "In an unsorted Singly Linked List, you must traverse node-by-node from the head to the tail, requiring O(n) comparisons in the worst case.");
            q1.addOption(new QuizOption("O(1)", 1, false));
            q1.addOption(new QuizOption("O(log n)", 2, false));
            q1.addOption(new QuizOption("O(n)", 3, true));
            q1.addOption(new QuizOption("O(n²)", 4, false));
            dsaQuiz.addQuestion(q1);

            QuizQuestion q2 = new QuizQuestion("Which data structure follows the LIFO (Last In, First Out) principle?", 2,
                    "A Stack strictly enforces Last-In, First-Out (LIFO) semantics, where elements are inserted and removed from the same end (top).");
            q2.addOption(new QuizOption("Queue", 1, false));
            q2.addOption(new QuizOption("Stack", 2, true));
            q2.addOption(new QuizOption("Binary Tree", 3, false));
            q2.addOption(new QuizOption("Priority Queue", 4, false));
            dsaQuiz.addQuestion(q2);

            QuizQuestion q3 = new QuizQuestion("Consider the following binary search tree (BST) property. Which statement is always true for every node X?", 3,
                    "By standard BST definition, all values in the left subtree must be less than (or equal to) the root, and all values in the right subtree must be greater than the root.");
            q3.addOption(new QuizOption("Left subtree keys are greater than X.key", 1, false));
            q3.addOption(new QuizOption("Left subtree keys are less than or equal to X.key, and right subtree keys are greater than X.key", 2, true));
            q3.addOption(new QuizOption("Right subtree keys are strictly less than X.key", 3, false));
            q3.addOption(new QuizOption("Both subtrees have the exact same depth", 4, false));
            dsaQuiz.addQuestion(q3);

            QuizQuestion q4 = new QuizQuestion("What is the best-case time complexity of standard Merge Sort algorithm?", 4,
                    "Merge Sort always recursively splits the array in half (log n levels) and performs O(n) merging work per level, giving O(n log n) in all cases (best, average, and worst).");
            q4.addOption(new QuizOption("O(n log n)", 1, true));
            q4.addOption(new QuizOption("O(n)", 2, false));
            q4.addOption(new QuizOption("O(1)", 3, false));
            q4.addOption(new QuizOption("O(log n)", 4, false));
            dsaQuiz.addQuestion(q4);

            QuizQuestion q5 = new QuizQuestion("Which collision resolution technique in hash tables stores collided elements in linked lists outside the hash table buckets?", 5,
                    "Separate Chaining resolves collisions by creating a linked list (or dynamic list) for each bucket, appending all conflicting keys to that bucket’s list.");
            q5.addOption(new QuizOption("Linear Probing", 1, false));
            q5.addOption(new QuizOption("Quadratic Probing", 2, false));
            q5.addOption(new QuizOption("Separate Chaining", 3, true));
            q5.addOption(new QuizOption("Double Hashing", 4, false));
            dsaQuiz.addQuestion(q5);

            Quiz savedDsaQuiz = quizRepository.save(dsaQuiz);

            // Quiz 2: Operating Systems
            Quiz osQuiz = new Quiz(
                    "Operating Systems & Process Management",
                    "Deep dive into CPU scheduling, virtual memory, race conditions, semaphores, and deadlock prevention.",
                    "Operating Systems",
                    "Hard",
                    12,
                    true
            );

            QuizQuestion os1 = new QuizQuestion("Which of the following is NOT one of the four necessary Coffman conditions for a deadlock to occur?", 1,
                    "The deadlock condition is 'No Preemption' (resources cannot be forcibly taken). If preemption is allowed, deadlocks cannot occur.");
            os1.addOption(new QuizOption("Mutual Exclusion", 1, false));
            os1.addOption(new QuizOption("Hold and Wait", 2, false));
            os1.addOption(new QuizOption("Preemption Allowed", 3, true));
            os1.addOption(new QuizOption("Circular Wait", 4, false));
            osQuiz.addQuestion(os1);

            QuizQuestion os2 = new QuizQuestion("What happens during a context switch in a modern preemptive multitasking operating system?", 2,
                    "A context switch saves the program counter, CPU registers, and state of the preempted process into its PCB and restores another process from its PCB.");
            os2.addOption(new QuizOption("The entire operating system kernel is reloaded into ROM", 1, false));
            os2.addOption(new QuizOption("The CPU state and registers of the active process are saved, and the state of the next scheduled process is restored", 2, true));
            os2.addOption(new QuizOption("All cache memory and hard drives are cleared and formatted", 3, false));
            os2.addOption(new QuizOption("Only user passwords and network sockets are refreshed", 4, false));
            osQuiz.addQuestion(os2);

            QuizQuestion os3 = new QuizQuestion("What is the primary cause of 'Thrashing' in a virtual memory system?", 3,
                    "Thrashing occurs when the total working set exceeds physical RAM, forcing the operating system to continuously page fault and swap pages between RAM and disk.");
            os3.addOption(new QuizOption("The CPU clock speed is overheating", 1, false));
            os3.addOption(new QuizOption("A process spends more time swapping pages in and out of disk than executing instructions", 2, true));
            os3.addOption(new QuizOption("Too many users are sending network packets concurrently", 3, false));
            os3.addOption(new QuizOption("The file system partition is 100% full", 4, false));
            osQuiz.addQuestion(os3);

            QuizQuestion os4 = new QuizQuestion("Which CPU scheduling algorithm gives the theoretical minimum average waiting time for a given set of processes?", 4,
                    "Shortest Job First (SJF) is mathematically optimal because scheduling shorter burst times first minimizes the cumulative waiting time of remaining jobs.");
            os4.addOption(new QuizOption("First Come First Served (FCFS)", 1, false));
            os4.addOption(new QuizOption("Round Robin (RR)", 2, false));
            os4.addOption(new QuizOption("Shortest Job First (SJF)", 3, true));
            os4.addOption(new QuizOption("Priority Scheduling", 4, false));
            osQuiz.addQuestion(os4);

            QuizQuestion os5 = new QuizQuestion("What is an atomic instruction provided by hardware to implement critical section synchronization primitives (like spinlocks)?", 5,
                    "Test-and-Set (or Compare-and-Swap) is an atomic CPU instruction that tests and modifies the memory location in an indivisible step, preventing race conditions.");
            os5.addOption(new QuizOption("Test-and-Set", 1, true));
            os5.addOption(new QuizOption("DMA Transfer", 2, false));
            os5.addOption(new QuizOption("Interrupt Vectoring", 3, false));
            os5.addOption(new QuizOption("Page Table Walk", 4, false));
            osQuiz.addQuestion(os5);

            quizRepository.save(osQuiz);

            // Quiz 3: Database Management Systems
            Quiz dbQuiz = new Quiz(
                    "Database Management Systems & SQL Mastery",
                    "Relational algebra, normal forms (1NF, 2NF, 3NF, BCNF), indexing, and ACID transaction properties.",
                    "Database",
                    "Easy",
                    8,
                    true
            );

            QuizQuestion db1 = new QuizQuestion("What does the 'I' in ACID properties of relational database transactions represent?", 1,
                    "ACID stands for Atomicity, Consistency, Isolation, and Durability. Isolation guarantees concurrent transactions execute without interfering with one another.");
            db1.addOption(new QuizOption("Integrity", 1, false));
            db1.addOption(new QuizOption("Isolation", 2, true));
            db1.addOption(new QuizOption("Indexing", 3, false));
            db1.addOption(new QuizOption("Iteration", 4, false));
            dbQuiz.addQuestion(db1);

            QuizQuestion db2 = new QuizQuestion("Which normal form eliminates partial functional dependencies on a composite primary key?", 2,
                    "A relation is in 2NF if it is in 1NF and no non-prime attribute is functionally dependent on a proper subset of any candidate key (no partial dependencies).");
            db2.addOption(new QuizOption("First Normal Form (1NF)", 1, false));
            db2.addOption(new QuizOption("Second Normal Form (2NF)", 2, true));
            db2.addOption(new QuizOption("Third Normal Form (3NF)", 3, false));
            db2.addOption(new QuizOption("Boyce-Codd Normal Form (BCNF)", 4, false));
            dbQuiz.addQuestion(db2);

            QuizQuestion db3 = new QuizQuestion("Which SQL clause is used to filter records resulting from an aggregate function (e.g. COUNT or SUM)?", 3,
                    "WHERE filters individual table rows before aggregation, whereas HAVING filters aggregated groups after GROUP BY computation.");
            db3.addOption(new QuizOption("WHERE", 1, false));
            db3.addOption(new QuizOption("HAVING", 2, true));
            db3.addOption(new QuizOption("GROUP BY", 3, false));
            db3.addOption(new QuizOption("ORDER BY", 4, false));
            dbQuiz.addQuestion(db3);

            QuizQuestion db4 = new QuizQuestion("What type of index organizes data on disk in the physical order of the indexed key column?", 4,
                    "A Clustered Index determines the actual physical sorted order of table rows on disk. Hence, each table can have only one clustered index (usually on the primary key).");
            db4.addOption(new QuizOption("Clustered Index", 1, true));
            db4.addOption(new QuizOption("Non-Clustered Index", 2, false));
            db4.addOption(new QuizOption("Bitmap Index", 3, false));
            db4.addOption(new QuizOption("Hash Index", 4, false));
            dbQuiz.addQuestion(db4);

            QuizQuestion db5 = new QuizQuestion("Which relational algebra operation combines rows from two relations based on matching values in common attributes?", 5,
                    "Natural Join equates all attributes having identical names in both relations and eliminates duplicate columns.");
            db5.addOption(new QuizOption("Cartesian Product", 1, false));
            db5.addOption(new QuizOption("Natural Join", 2, true));
            db5.addOption(new QuizOption("Projection", 3, false));
            db5.addOption(new QuizOption("Selection", 4, false));
            dbQuiz.addQuestion(db5);

            Quiz savedDbQuiz = quizRepository.save(dbQuiz);

            // Quiz 4: Computer Networks
            Quiz cnQuiz = new Quiz(
                    "Computer Networks & Internet Protocols",
                    "OSI 7-layer model, TCP/IP stack, routing protocols, subnetting, DNS, and HTTP/HTTPS architecture.",
                    "Computer Networks",
                    "Medium",
                    10,
                    true
            );

            QuizQuestion cn1 = new QuizQuestion("At which layer of the OSI model does the Transport Layer Security (TLS/SSL) protocol primarily operate?", 1,
                    "TLS typically sits above the Transport Layer (TCP) and below the Application Layer (HTTP), commonly categorized at the Session/Presentation boundary in the OSI model.");
            cn1.addOption(new QuizOption("Network Layer", 1, false));
            cn1.addOption(new QuizOption("Transport/Session Layer", 2, true));
            cn1.addOption(new QuizOption("Physical Layer", 3, false));
            cn1.addOption(new QuizOption("Data Link Layer", 4, false));
            cnQuiz.addQuestion(cn1);

            QuizQuestion cn2 = new QuizQuestion("How many packets are exchanged in a standard TCP connection establishment handshake?", 2,
                    "TCP uses a 3-way handshake: Client sends SYN, Server responds with SYN-ACK, and Client completes connection with ACK.");
            cn2.addOption(new QuizOption("2 packets (SYN, ACK)", 1, false));
            cn2.addOption(new QuizOption("3 packets (SYN, SYN-ACK, ACK)", 2, true));
            cn2.addOption(new QuizOption("4 packets (SYN, ACK, FIN, ACK)", 3, false));
            cn2.addOption(new QuizOption("1 packet (SYN)", 4, false));
            cnQuiz.addQuestion(cn2);

            QuizQuestion cn3 = new QuizQuestion("What is the default subnet mask for an IPv4 Class C network in standard notation?", 3,
                    "Class C networks allocate 24 bits for the network identifier and 8 bits for host addresses, represented by subnet mask 255.255.255.0.");
            cn3.addOption(new QuizOption("255.0.0.0 (/8)", 1, false));
            cn3.addOption(new QuizOption("255.255.0.0 (/16)", 2, false));
            cn3.addOption(new QuizOption("255.255.255.0 (/24)", 3, true));
            cn3.addOption(new QuizOption("255.255.255.255 (/32)", 4, false));
            cnQuiz.addQuestion(cn3);

            QuizQuestion cn4 = new QuizQuestion("Which protocol is responsible for resolving a known IP address to a local physical MAC hardware address?", 4,
                    "ARP (Address Resolution Protocol) broadcasts a query across the local link layer network to determine the MAC address associated with an IP address.");
            cn4.addOption(new QuizOption("DNS", 1, false));
            cn4.addOption(new QuizOption("DHCP", 2, false));
            cn4.addOption(new QuizOption("ARP", 3, true));
            cn4.addOption(new QuizOption("ICMP", 4, false));
            cnQuiz.addQuestion(cn4);

            QuizQuestion cn5 = new QuizQuestion("What transport protocol does standard DNS predominantly use for standard name-resolution queries?", 5,
                    "Standard DNS queries and responses use UDP on port 53 for speed and minimal overhead (TCP port 53 is used for large zone transfers).");
            cn5.addOption(new QuizOption("UDP port 53", 1, true));
            cn5.addOption(new QuizOption("TCP port 80", 2, false));
            cn5.addOption(new QuizOption("ICMP port 21", 3, false));
            cn5.addOption(new QuizOption("BGP port 179", 4, false));
            cnQuiz.addQuestion(cn5);

            quizRepository.save(cnQuiz);

            // Quiz 5: Mathematics
            Quiz mathQuiz = new Quiz(
                    "Discrete Mathematics & Boolean Logic",
                    "Challenge your mastery of Set Theory, Propositional Logic, Graph Theory, and Combinatorics.",
                    "Mathematics",
                    "Hard",
                    15,
                    true
            );

            QuizQuestion m1 = new QuizQuestion("If A and B are two finite sets with |A| = 10, |B| = 8, and |A ∩ B| = 4, what is |A ∪ B|?", 1,
                    "By the Principle of Inclusion-Exclusion: |A ∪ B| = |A| + |B| - |A ∩ B| = 10 + 8 - 4 = 14.");
            m1.addOption(new QuizOption("12", 1, false));
            m1.addOption(new QuizOption("14", 2, true));
            m1.addOption(new QuizOption("18", 3, false));
            m1.addOption(new QuizOption("22", 4, false));
            mathQuiz.addQuestion(m1);

            QuizQuestion m2 = new QuizQuestion("Which of the following logical equivalences represents De Morgan's Law for conjunction?", 2,
                    "De Morgan's law states that ¬(P ∧ Q) ≡ ¬P ∨ ¬Q.");
            m2.addOption(new QuizOption("¬(P ∧ Q) ≡ ¬P ∨ ¬Q", 1, true));
            m2.addOption(new QuizOption("¬(P ∧ Q) ≡ ¬P ∧ ¬Q", 2, false));
            m2.addOption(new QuizOption("¬(P ∨ Q) ≡ ¬P ∨ ¬Q", 3, false));
            m2.addOption(new QuizOption("(P → Q) ≡ (¬P → ¬Q)", 4, false));
            mathQuiz.addQuestion(m2);

            QuizQuestion m3 = new QuizQuestion("In an undirected connected simple graph with V vertices and E edges, what condition guarantees an Eulerian circuit?", 3,
                    "Euler's theorem states that a connected undirected graph has an Eulerian circuit if and only if every vertex has an even degree.");
            m3.addOption(new QuizOption("Every vertex has an odd degree", 1, false));
            m3.addOption(new QuizOption("Every vertex has an even degree", 2, true));
            m3.addOption(new QuizOption("E = V - 1", 3, false));
            m3.addOption(new QuizOption("The graph is bipartite", 4, false));
            mathQuiz.addQuestion(m3);

            QuizQuestion m4 = new QuizQuestion("How many distinct subsets does a set containing 6 elements have?", 4,
                    "The number of subsets of a finite set of n elements is 2^n. For n = 6, 2^6 = 64.");
            m4.addOption(new QuizOption("32", 1, false));
            m4.addOption(new QuizOption("36", 2, false));
            m4.addOption(new QuizOption("64", 3, true));
            m4.addOption(new QuizOption("128", 4, false));
            mathQuiz.addQuestion(m4);

            QuizQuestion m5 = new QuizQuestion("What is the value of C(6, 2), the combination of choosing 2 items from 6?", 5,
                    "C(6, 2) = 6! / (2! * 4!) = (6 * 5) / 2 = 15.");
            m5.addOption(new QuizOption("12", 1, false));
            m5.addOption(new QuizOption("15", 2, true));
            m5.addOption(new QuizOption("30", 3, false));
            m5.addOption(new QuizOption("60", 4, false));
            mathQuiz.addQuestion(m5);

            quizRepository.save(mathQuiz);

            // 3. Seed baseline initial attempts only when demo student is explicitly enabled
            if (demoStudent != null) {
                QuizAttempt attempt1 = new QuizAttempt(demoStudent.getId(), demoStudent.getEmail(), demoStudent.getFullName(), savedDsaQuiz, 5);
                attempt1.setStartTime(LocalDateTime.now().minusHours(24));
                attempt1.setSubmissionTime(LocalDateTime.now().minusHours(23).minusMinutes(50));
                attempt1.setScore(80);
                attempt1.setCorrectCount(4);
                attempt1.setIncorrectCount(1);
                attempt1.setUnansweredCount(0);
                attempt1.setTimeSpentSeconds(320);
                attempt1.setStatus(AttemptStatus.COMPLETED);
                QuizAttempt savedAttempt1 = attemptRepository.save(attempt1);

                // Seed answer records for attempt1
                for (int i = 0; i < savedDsaQuiz.getQuestions().size(); i++) {
                    QuizQuestion q = savedDsaQuiz.getQuestions().get(i);
                    QuizOption selected = (i == 3)
                            ? q.getOptions().stream().filter(o -> !o.isCorrect()).findFirst().orElse(null)
                            : q.getOptions().stream().filter(QuizOption::isCorrect).findFirst().orElse(null);

                    QuizAnswer ans = new QuizAnswer(savedAttempt1, q, selected, i != 3, i == 3);
                    answerRepository.save(ans);
                }

                // Seed second baseline attempt
                QuizAttempt attempt2 = new QuizAttempt(demoStudent.getId(), demoStudent.getEmail(), demoStudent.getFullName(), savedDbQuiz, 5);
                attempt2.setStartTime(LocalDateTime.now().minusHours(48));
                attempt2.setSubmissionTime(LocalDateTime.now().minusHours(47).minusMinutes(55));
                attempt2.setScore(100);
                attempt2.setCorrectCount(5);
                attempt2.setIncorrectCount(0);
                attempt2.setUnansweredCount(0);
                attempt2.setTimeSpentSeconds(245);
                attempt2.setStatus(AttemptStatus.COMPLETED);
                QuizAttempt savedAttempt2 = attemptRepository.save(attempt2);

                for (QuizQuestion q : savedDbQuiz.getQuestions()) {
                    QuizOption selected = q.getOptions().stream().filter(QuizOption::isCorrect).findFirst().orElse(null);
                    QuizAnswer ans = new QuizAnswer(savedAttempt2, q, selected, true, false);
                    answerRepository.save(ans);
                }

                log.info("Sample quizzes and baseline demo attempt records successfully seeded.");
            } else {
                log.info("Sample quizzes successfully seeded.");
            }
        }

        // 3. Seed demo resumes only when demo student is explicitly enabled
        if (demoStudent != null && resumeRepository.count() == 0) {
            log.info("Seeding initial student resumes into database...");

            com.studysync.model.Resume cv1 = new com.studysync.model.Resume(
                    demoStudent,
                    "Software Engineer Intern (Campus Placements)",
                    "modern-blue",
                    "Software Development Engineer / Full-Stack Intern"
            );
            cv1.setFullName("Riya Shrivastava");
            cv1.setProfessionalTitle("Computer Science Undergraduate & Full-Stack Developer");
            cv1.setEmail("riya.shrivastava@studysync.edu");
            cv1.setPhone("+91 98765 43210");
            cv1.setLocation("Pune, Maharashtra, India");
            cv1.setLinkedin("https://linkedin.com/in/riya-shrivastava");
            cv1.setGithub("https://github.com/riya-shrivastava");
            cv1.setWebsite("https://riyashrivastava.dev");
            cv1.setSummary("Passionate and results-driven Computer Science undergraduate with hands-on expertise building enterprise full-stack web applications using Java Spring Boot, React, and MySQL. Proven track record of architecting scalable productivity tools and excelling in collegiate hackathons. Seeking a Software Engineer Internship to leverage algorithm design and software engineering best practices.");

            cv1.setEducationJson("[{\"id\":\"edu-1\",\"degree\":\"Bachelor of Technology in Computer Science & Engineering\",\"institution\":\"National Institute of Technology\",\"location\":\"Pune, India\",\"startDate\":\"Aug 2022\",\"endDate\":\"May 2026\",\"gpa\":\"8.9 / 10.0 CGPA\",\"highlights\":\"Relevant Coursework: Data Structures & Algorithms, Database Management Systems, Operating Systems, Computer Networks, Software Engineering.\"},{\"id\":\"edu-2\",\"degree\":\"Senior Secondary Certificate (Class XII - CBSE)\",\"institution\":\"Delhi Public School\",\"location\":\"Pune, India\",\"startDate\":\"Apr 2020\",\"endDate\":\"Mar 2022\",\"gpa\":\"94.6%\",\"highlights\":\"Major in Physics, Chemistry, Mathematics, and Computer Science with Python.\"}]");

            cv1.setTechnicalSkillsJson("{\"languages\":[\"Java\",\"JavaScript (ES6+)\",\"TypeScript\",\"SQL\",\"Python\",\"C++\"],\"frameworks\":[\"React\",\"Spring Boot\",\"Spring Data JPA\",\"Node.js\",\"Tailwind CSS\",\"Hibernate\"],\"developerTools\":[\"Git\",\"GitHub\",\"Docker\",\"Postman\",\"Maven\",\"Vite\",\"VS Code\"],\"databases\":[\"MySQL\",\"PostgreSQL\",\"H2 Database\",\"MongoDB\"]}");

            cv1.setSoftSkillsJson("[\"Analytical Problem Solving\",\"Cross-functional Team Collaboration\",\"Agile / Scrum Methodologies\",\"Technical Communication\",\"Time Management & Leadership\"]");

            cv1.setProjectsJson("[{\"id\":\"proj-1\",\"title\":\"StudySync — Full-Stack Academic Management Platform\",\"techStack\":\"React, Vite, Java Spring Boot, MySQL, Spring Data JPA, Tailwind CSS\",\"link\":\"https://github.com/riya-shrivastava/StudySync\",\"startDate\":\"Aug 2026\",\"endDate\":\"Present\",\"bullets\":[\"Engineered an end-to-end student study productivity platform featuring a secure Quiz Center with server-side scoring, countdown timer, and detailed analytics.\",\"Built robust RESTful APIs in Spring Boot with JPA transactional boundaries, ownership validation, and sub-100ms response times.\",\"Crafted an intuitive, responsive dashboard UI with dark/light themes, Tailwind CSS design system, and accessible component library.\"]},{\"id\":\"proj-2\",\"title\":\"CampusVibe — University Social & Event Hub\",\"techStack\":\"Java Spring Boot, Thymeleaf, MySQL, Bootstrap 5\",\"link\":\"https://github.com/riya-shrivastava/campusVibe\",\"startDate\":\"Jan 2025\",\"endDate\":\"Apr 2025\",\"bullets\":[\"Developed a centralized portal for 5,000+ university students to discover campus workshops, RSVP to hackathons, and manage club memberships.\",\"Implemented relational database schema in MySQL with optimized indexes, reducing event query execution latency by 35%.\"]}]");

            cv1.setExperienceJson("[{\"id\":\"exp-1\",\"role\":\"Software Engineering Intern\",\"company\":\"TechVanguard Solutions Pvt. Ltd.\",\"location\":\"Bengaluru, India (Hybrid)\",\"startDate\":\"Jun 2025\",\"endDate\":\"Aug 2025\",\"current\":false,\"bullets\":[\"Collaborated with the backend team to build microservices in Spring Boot for an internal inventory and order processing engine.\",\"Wrote comprehensive JUnit 5 integration test suites achieving 88% code coverage, cutting production bug escape rates significantly.\"]},{\"id\":\"exp-2\",\"role\":\"Undergraduate Teaching & Research Assistant\",\"company\":\"Department of Computer Science, NIT\",\"location\":\"Pune, India\",\"startDate\":\"Jan 2025\",\"endDate\":\"Present\",\"current\":true,\"bullets\":[\"Mentored 60+ junior students in Data Structures laboratory sessions covering Linked Lists, Binary Trees, and Graph Traversal algorithms.\"]}]");

            cv1.setCertificationsJson("[{\"id\":\"cert-1\",\"name\":\"Oracle Certified Associate, Java SE 17 Programmer\",\"issuer\":\"Oracle Corporation\",\"date\":\"Jul 2024\",\"credentialUrl\":\"https://oracle.com/certview/verify\"},{\"id\":\"cert-2\",\"name\":\"AWS Certified Cloud Practitioner\",\"issuer\":\"Amazon Web Services\",\"date\":\"Nov 2024\",\"credentialUrl\":\"https://aws.amazon.com/verification\"}]");

            cv1.setAchievementsJson("[\"Winner (1st Place) — Inter-College Smart Campus Hackathon 2024 among 45 participating teams.\",\"Ranked Top 5% across 20,000+ competitors on LeetCode with 450+ solved algorithmic problems.\",\"Awarded University Academic Merit Scholarship for maintaining top 3 rank in Department of Computer Science.\"]");

            resumeRepository.save(cv1);

            // Resume 2: Minimal style
            com.studysync.model.Resume cv2 = new com.studysync.model.Resume(
                    demoStudent,
                    "Fresher Graduate Resume (Minimal Style)",
                    "minimal-professional",
                    "Junior Software Engineer"
            );
            cv2.setFullName("Riya Shrivastava");
            cv2.setProfessionalTitle("Full-Stack Developer & Tech Enthusiast");
            cv2.setEmail("riya.shrivastava@studysync.edu");
            cv2.setPhone("+91 98765 43210");
            cv2.setLocation("Pune, India");
            cv2.setLinkedin("https://linkedin.com/in/riya-shrivastava");
            cv2.setGithub("https://github.com/riya-shrivastava");
            cv2.setSummary("Detail-oriented software engineer with solid grounding in OOP principles, relational database design, and modern front-end frameworks. Eager to contribute clean code, proactive problem-solving, and quick learning capabilities to high-impact development teams.");
            cv2.setEducationJson("[{\"id\":\"edu-1\",\"degree\":\"B.Tech in Computer Science & Engineering\",\"institution\":\"National Institute of Technology\",\"location\":\"Pune, India\",\"startDate\":\"2022\",\"endDate\":\"2026\",\"gpa\":\"8.9 CGPA\",\"highlights\":\"Dean’s Honor List: 2023, 2024. Focus on System Architecture and Cloud Computing.\"}]");
            cv2.setTechnicalSkillsJson("{\"languages\":[\"Java\",\"JavaScript\",\"SQL\",\"Python\"],\"frameworks\":[\"React\",\"Spring Boot\",\"Node.js\",\"Tailwind CSS\"],\"developerTools\":[\"Git\",\"Docker\",\"Postman\",\"Maven\"],\"databases\":[\"MySQL\",\"PostgreSQL\"]}");
            cv2.setSoftSkillsJson("[\"Analytical Thinking\",\"Teamwork\",\"Clear Written & Verbal Communication\",\"Self-Motivation\"]");
            cv2.setProjectsJson("[{\"id\":\"proj-1\",\"title\":\"StudySync Productivity Suite\",\"techStack\":\"React, Spring Boot, MySQL\",\"link\":\"https://github.com/riya-shrivastava/StudySync\",\"startDate\":\"2026\",\"endDate\":\"Present\",\"bullets\":[\"Built web application with interactive quiz engine, Pomodoro study sessions, and comprehensive student metrics.\",\"Integrated secure session authentication and RESTful communication.\"]}]");
            cv2.setAchievementsJson("[\"Published paper on Student Study Pattern Analytics in College Tech Journal.\",\"Active contributor to open-source student productivity tooling.\"]");

            resumeRepository.save(cv2);

            log.info("Demo student resumes successfully seeded.");
        }
    }

    private User seedDemoStudent() {
        if (demoStudentEmail == null || demoStudentEmail.isBlank()
                || demoStudentPassword == null || demoStudentPassword.isBlank()) {
            log.warn("Skipping demo student seed: STUDYSYNC_DEMO_STUDENT_EMAIL and STUDYSYNC_DEMO_STUDENT_PASSWORD must be set.");
            return null;
        }
        String normalizedEmail = demoStudentEmail.trim().toLowerCase();
        User student = userRepository.findByEmail(normalizedEmail).orElseGet(() -> {
            User u = new User(normalizedEmail, "Riya Sharma",
                    authService.encodePassword(demoStudentPassword), "STUDENT");
            return userRepository.save(u);
        });
        if (!student.getPassword().startsWith("$2")) {
            student.setPassword(authService.encodePassword(demoStudentPassword));
            userRepository.save(student);
        }
        return student;
    }

    private void seedDemoAdmin() {
        if (demoAdminEmail == null || demoAdminEmail.isBlank()
                || demoAdminPassword == null || demoAdminPassword.isBlank()) {
            log.warn("Skipping demo admin seed: STUDYSYNC_DEMO_ADMIN_EMAIL and STUDYSYNC_DEMO_ADMIN_PASSWORD must be set.");
            return;
        }
        String normalizedEmail = demoAdminEmail.trim().toLowerCase();
        if (!userRepository.existsByEmail(normalizedEmail)) {
            userRepository.save(new User(normalizedEmail, "System Admin",
                    authService.encodePassword(demoAdminPassword), "ADMIN"));
        } else {
            userRepository.findByEmail(normalizedEmail).ifPresent(admin -> {
                if (!admin.getPassword().startsWith("$2")) {
                    admin.setPassword(authService.encodePassword(demoAdminPassword));
                    userRepository.save(admin);
                }
            });
        }
    }
}
