/**
 * StudySync CV Builder - Mock Data & Template Definitions
 * Contains pre-populated academic & student resumes, empty templates, and theme metadata.
 */

export const CV_TEMPLATES = [
  {
    id: 'modern-blue',
    name: 'Modern Blue',
    description: 'Contemporary headers with vibrant blue/cyan accents, elegant section badges, and balanced spacing.',
    accentColor: '#0284c7', // cyan-600 / primary
    badgeVariant: 'primary',
  },
  {
    id: 'minimal-professional',
    name: 'Minimal Professional',
    description: 'Timeless slate typography with refined horizontal rules. ATS-optimized and ultra-clean for corporate roles.',
    accentColor: '#0f172a', // navy-900
    badgeVariant: 'neutral',
  },
  {
    id: 'student-fresher',
    name: 'Student / Fresher',
    description: 'Tailored for campus placements & internships, emphasizing Education, Capstone Projects, and Technical Badges.',
    accentColor: '#7c3aed', // secondary-600 (purple)
    badgeVariant: 'secondary',
  },
];

export const INITIAL_RESUMES = [
  {
    id: 'cv-riya-cs-2026',
    title: 'Software Engineer Intern (Campus Placements)',
    templateId: 'modern-blue',
    targetRole: 'Software Development Engineer / Full-Stack Intern',
    updatedAt: '2026-10-24T18:30:00.000Z',
    personalInfo: {
      fullName: 'Riya Shrivastava',
      title: 'Computer Science Undergraduate & Full-Stack Developer',
      email: 'riya.shrivastava@studysync.edu',
      phone: '+91 98765 43210',
      location: 'Pune, Maharashtra, India',
      linkedin: 'https://linkedin.com/in/riya-shrivastava',
      github: 'https://github.com/riya-shrivastava',
      website: 'https://riyashrivastava.dev',
    },
    summary:
      'Passionate and results-driven Computer Science undergraduate with hands-on expertise building enterprise full-stack web applications using Java Spring Boot, React, and MySQL. Proven track record of architecting scalable productivity tools and excelling in collegiate hackathons. Seeking a Software Engineer Internship to leverage algorithm design and software engineering best practices.',
    education: [
      {
        id: 'edu-1',
        degree: 'Bachelor of Technology in Computer Science & Engineering',
        institution: 'National Institute of Technology',
        location: 'Pune, India',
        startDate: 'Aug 2022',
        endDate: 'May 2026',
        gpa: '8.9 / 10.0 CGPA',
        highlights: 'Relevant Coursework: Data Structures & Algorithms, Database Management Systems, Operating Systems, Computer Networks, Software Engineering, Object-Oriented Programming.',
      },
      {
        id: 'edu-2',
        degree: 'Senior Secondary Certificate (Class XII - CBSE)',
        institution: 'Delhi Public School',
        location: 'Pune, India',
        startDate: 'Apr 2020',
        endDate: 'Mar 2022',
        gpa: '94.6%',
        highlights: 'Major in Physics, Chemistry, Mathematics, and Computer Science with Python.',
      },
    ],
    technicalSkills: {
      languages: ['Java', 'JavaScript (ES6+)', 'TypeScript', 'SQL', 'Python', 'C++'],
      frameworks: ['React', 'Spring Boot', 'Spring Data JPA', 'Node.js', 'Tailwind CSS', 'Hibernate'],
      developerTools: ['Git', 'GitHub', 'Docker', 'Postman', 'Maven', 'Vite', 'VS Code', 'IntelliJ IDEA'],
      databases: ['MySQL', 'PostgreSQL', 'H2 Database', 'MongoDB'],
    },
    softSkills: [
      'Analytical Problem Solving',
      'Cross-functional Team Collaboration',
      'Agile / Scrum Methodologies',
      'Technical Communication',
      'Time Management & Leadership',
    ],
    projects: [
      {
        id: 'proj-1',
        title: 'StudySync — Full-Stack Academic Management Platform',
        techStack: 'React, Vite, Java Spring Boot, MySQL, Spring Data JPA, Tailwind CSS',
        link: 'https://github.com/riya-shrivastava/StudySync',
        startDate: 'Aug 2026',
        endDate: 'Present',
        bullets: [
          'Engineered an end-to-end student study productivity platform featuring a secure Quiz Center with server-side scoring, countdown timer, and detailed analytics.',
          'Built robust RESTful APIs in Spring Boot with JPA transactional boundaries, ownership validation, and sub-100ms response times.',
          'Crafted an intuitive, responsive dashboard UI with dark/light themes, Tailwind CSS design system, and accessible component library.',
        ],
      },
      {
        id: 'proj-2',
        title: 'CampusVibe — University Social & Event Hub',
        techStack: 'Java Spring Boot, Thymeleaf, MySQL, Bootstrap 5',
        link: 'https://github.com/riya-shrivastava/campusVibe',
        startDate: 'Jan 2025',
        endDate: 'Apr 2025',
        bullets: [
          'Developed a centralized portal for 5,000+ university students to discover campus workshops, RSVP to hackathons, and manage club memberships.',
          'Implemented relational database schema in MySQL with optimized indexes, reducing event query execution latency by 35%.',
          'Integrated multi-role authorization for student participants, club coordinators, and faculty advisors.',
        ],
      },
      {
        id: 'proj-3',
        title: 'Algorithmic Graph & Pathfinding Visualizer',
        techStack: 'JavaScript, HTML5 Canvas API, CSS3',
        link: 'https://github.com/riya-shrivastava/pathfinding-visualizer',
        startDate: 'Sep 2024',
        endDate: 'Nov 2024',
        bullets: [
          'Created interactive visual simulation demonstrating Dijkstra, A* Search, BFS, and DFS pathfinding traversal on customizable 2D grid mazes.',
          'Optimized frame rendering loops for 60 FPS animation utilizing requestAnimationFrame and min-heaps for priority queue operations.',
        ],
      },
    ],
    experience: [
      {
        id: 'exp-1',
        role: 'Software Engineering Intern',
        company: 'TechVanguard Solutions Pvt. Ltd.',
        location: 'Bengaluru, India (Hybrid)',
        startDate: 'Jun 2025',
        endDate: 'Aug 2025',
        current: false,
        bullets: [
          'Collaborated with the backend team to build microservices in Spring Boot for an internal inventory and order processing engine.',
          'Wrote comprehensive JUnit 5 integration test suites achieving 88% code coverage, cutting production bug escape rates significantly.',
          'Participated in daily standups, code reviews, and automated CI/CD pipeline deployments.',
        ],
      },
      {
        id: 'exp-2',
        role: 'Undergraduate Teaching & Research Assistant',
        company: 'Department of Computer Science, NIT',
        location: 'Pune, India',
        startDate: 'Jan 2025',
        endDate: 'Present',
        current: true,
        bullets: [
          'Mentored 60+ junior students in Data Structures laboratory sessions covering Linked Lists, Binary Trees, and Graph Traversal algorithms.',
          'Conducted weekly coding review clinics and evaluated algorithmic programming assignments.',
        ],
      },
    ],
    certifications: [
      {
        id: 'cert-1',
        name: 'Oracle Certified Associate, Java SE 17 Programmer',
        issuer: 'Oracle Corporation',
        date: 'Jul 2024',
        credentialUrl: 'https://oracle.com/certview/verify',
      },
      {
        id: 'cert-2',
        name: 'AWS Certified Cloud Practitioner',
        issuer: 'Amazon Web Services',
        date: 'Nov 2024',
        credentialUrl: 'https://aws.amazon.com/verification',
      },
    ],
    achievements: [
      'Winner (1st Place) — Inter-College Smart Campus Hackathon 2024 among 45 participating teams.',
      'Ranked Top 5% across 20,000+ competitors on LeetCode with 450+ solved algorithmic problems.',
      'Awarded University Academic Merit Scholarship for maintaining top 3 rank in Department of Computer Science.',
    ],
  },
  {
    id: 'cv-fresher-general',
    title: 'Fresher Graduate Resume (Minimal Style)',
    templateId: 'minimal-professional',
    targetRole: 'Junior Software Engineer',
    updatedAt: '2026-10-20T10:15:00.000Z',
    personalInfo: {
      fullName: 'Riya Shrivastava',
      title: 'Full-Stack Developer & Tech Enthusiast',
      email: 'riya.shrivastava@studysync.edu',
      phone: '+91 98765 43210',
      location: 'Pune, India',
      linkedin: 'https://linkedin.com/in/riya-shrivastava',
      github: 'https://github.com/riya-shrivastava',
      website: '',
    },
    summary:
      'Detail-oriented software engineer with solid grounding in OOP principles, relational database design, and modern front-end frameworks. Eager to contribute clean code, proactive problem-solving, and quick learning capabilities to high-impact development teams.',
    education: [
      {
        id: 'edu-1',
        degree: 'B.Tech in Computer Science & Engineering',
        institution: 'National Institute of Technology',
        location: 'Pune, India',
        startDate: '2022',
        endDate: '2026',
        gpa: '8.9 CGPA',
        highlights: 'Dean’s Honor List: 2023, 2024. Focus on System Architecture and Cloud Computing.',
      },
    ],
    technicalSkills: {
      languages: ['Java', 'JavaScript', 'SQL', 'Python'],
      frameworks: ['React', 'Spring Boot', 'Node.js', 'Tailwind CSS'],
      developerTools: ['Git', 'Docker', 'Postman', 'Maven'],
      databases: ['MySQL', 'PostgreSQL'],
    },
    softSkills: ['Analytical Thinking', 'Teamwork', 'Clear Written & Verbal Communication', 'Self-Motivation'],
    projects: [
      {
        id: 'proj-1',
        title: 'StudySync Productivity Suite',
        techStack: 'React, Spring Boot, MySQL',
        link: 'https://github.com/riya-shrivastava/StudySync',
        startDate: '2026',
        endDate: 'Present',
        bullets: [
          'Built web application with interactive quiz engine, Pomodoro study sessions, and comprehensive student metrics.',
          'Integrated secure session authentication and RESTful communication.',
        ],
      },
    ],
    experience: [],
    certifications: [
      {
        id: 'cert-1',
        name: 'Meta Front-End Developer Professional Certificate',
        issuer: 'Coursera / Meta',
        date: '2024',
        credentialUrl: '',
      },
    ],
    achievements: [
      'Published paper on Student Study Pattern Analytics in College Tech Journal.',
      'Active contributor to open-source student productivity tooling.',
    ],
  },
];

export const EMPTY_RESUME = {
  id: '',
  title: 'Untitled Resume',
  templateId: 'modern-blue',
  targetRole: '',
  updatedAt: new Date().toISOString(),
  personalInfo: {
    fullName: '',
    title: '',
    email: '',
    phone: '',
    location: '',
    linkedin: '',
    github: '',
    website: '',
  },
  summary: '',
  education: [
    {
      id: 'edu-default',
      degree: '',
      institution: '',
      location: '',
      startDate: '',
      endDate: '',
      gpa: '',
      highlights: '',
    },
  ],
  technicalSkills: {
    languages: [],
    frameworks: [],
    developerTools: [],
    databases: [],
  },
  softSkills: [],
  projects: [
    {
      id: 'proj-default',
      title: '',
      techStack: '',
      link: '',
      startDate: '',
      endDate: '',
      bullets: [''],
    },
  ],
  experience: [],
  certifications: [],
  achievements: [],
};
