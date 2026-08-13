package com.example.data.models

object MockData {
    val coursesList = listOf(
        Course(
            id = "crs_1",
            name = "B.Sc. Computer Science",
            category = "Computer Science",
            durationYears = "3 Years",
            degreeType = "Undergraduate",
            requiredQualification = "Class 12 (Science with Mathematics)",
            avgFeePerYear = "₹18,000 - ₹35,000 / year",
            skillsLearned = listOf("C/C++", "Python", "Data Structures", "Linux", "Web Development", "Cybersecurity Basics"),
            careerPaths = listOf("Software Developer", "Data Analyst", "Cybersecurity Analyst", "Cloud Engineer", "AI Engineer", "System Administrator"),
            description = "A comprehensive undergraduate program focusing on computer programming, algorithms, software development, database management, and emerging technologies."
        ),
        Course(
            id = "crs_2",
            name = "B.Tech Computer Engineering",
            category = "Engineering",
            durationYears = "4 Years",
            degreeType = "Undergraduate",
            requiredQualification = "Class 12 Science (MHT-CET / JEE Main)",
            avgFeePerYear = "₹85,000 - ₹1,60,000 / year",
            skillsLearned = listOf("Java/Kotlin", "Cloud Computing", "Computer Networks", "Software Architecture", "AI/ML", "OS Internals"),
            careerPaths = listOf("Software Engineer", "Full Stack Developer", "DevOps Engineer", "Cloud Solutions Architect", "Machine Learning Engineer"),
            description = "High-demand engineering program blending software systems, hardware-software integration, cloud infrastructure, and advanced computing."
        ),
        Course(
            id = "crs_3",
            name = "Diploma in Information Technology",
            category = "Diploma",
            durationYears = "3 Years",
            degreeType = "Diploma",
            requiredQualification = "Class 10 (SSC)",
            avgFeePerYear = "₹12,000 - ₹28,000 / year",
            skillsLearned = listOf("C Programming", "HTML/CSS/JS", "Networking", "Database Management", "Hardware Maintenance"),
            careerPaths = listOf("IT Support Executive", "Junior Developer", "Network Technician", "Web Specialist"),
            description = "Hands-on technical diploma after SSC designed for quick entry into IT support, networking, and software development roles."
        ),
        Course(
            id = "crs_4",
            name = "B.Com (Banking & Finance)",
            category = "Commerce",
            durationYears = "3 Years",
            degreeType = "Undergraduate",
            requiredQualification = "Class 12 (Commerce / Any Stream)",
            avgFeePerYear = "₹12,000 - ₹25,000 / year",
            skillsLearned = listOf("Financial Accounting", "GST & Taxation", "Tally Prime", "Banking Operations", "Business Analytics"),
            careerPaths = listOf("Financial Analyst", "Accountant", "Bank Probationary Officer", "Tax Consultant", "Audit Assistant"),
            description = "In-depth commerce curriculum focused on modern banking systems, corporate financial analysis, taxation laws, and accounting tools."
        ),
        Course(
            id = "crs_5",
            name = "B.Sc. Agriculture",
            category = "Agriculture",
            durationYears = "4 Years",
            degreeType = "Undergraduate",
            requiredQualification = "Class 12 (Science PCB/PCM)",
            avgFeePerYear = "₹25,000 - ₹50,000 / year",
            skillsLearned = listOf("Agronomy", "Soil Science", "Precision Farming", "Agri-Tech IoT", "Pest Management", "Agribusiness"),
            careerPaths = listOf("Agri-Tech Consultant", "Farm Manager", "Agricultural Officer", "Seed Technologist", "Agri-Entrepreneur"),
            description = "Specialized degree for modern agricultural technology, organic farming, precision soil management, and Maharashtra agribusiness."
        ),
        Course(
            id = "crs_6",
            name = "B.A. Mass Communication & Journalism",
            category = "Arts",
            durationYears = "3 Years",
            degreeType = "Undergraduate",
            requiredQualification = "Class 12 (Any Stream)",
            avgFeePerYear = "₹15,000 - ₹40,000 / year",
            skillsLearned = listOf("Digital Media Production", "News Writing", "PR & Advertising", "Video Editing", "Content Strategy"),
            careerPaths = listOf("Digital Journalist", "Content Creator", "PR Specialist", "Social Media Strategist", "Media Executive"),
            description = "Creative program training students in modern digital journalism, investigative reporting, broadcasting, and strategic communications."
        ),
        Course(
            id = "crs_7",
            name = "BCA (Bachelor of Computer Applications)",
            category = "Computer Science",
            durationYears = "3 Years",
            degreeType = "Undergraduate",
            requiredQualification = "Class 12 (Any stream with English)",
            avgFeePerYear = "₹25,000 - ₹55,000 / year",
            skillsLearned = listOf("Java", "Web Technologies", "Database Systems", "App Development", "Software Testing"),
            careerPaths = listOf("Application Developer", "Database Administrator", "QA Engineer", "UI/UX Designer"),
            description = "Application-oriented computing program focusing on practical programming languages, web app creation, and mobile app design."
        ),
        Course(
            id = "crs_8",
            name = "B.Tech Cyber Security & Digital Forensics",
            category = "Engineering",
            durationYears = "4 Years",
            degreeType = "Undergraduate",
            requiredQualification = "Class 12 Science (PCM)",
            avgFeePerYear = "₹90,000 - ₹1,75,000 / year",
            skillsLearned = listOf("Ethical Hacking", "Network Defense", "Cryptography", "Incident Response", "Digital Forensics"),
            careerPaths = listOf("Cybersecurity Specialist", "SOC Analyst", "Penetration Tester", "Security Architect"),
            description = "Cutting-edge specialization preparing engineers to defend critical digital infrastructure, conduct forensic audits, and manage threats."
        ),
        Course(
            id = "crs_9",
            name = "B.Sc. Biotechnology",
            category = "Science",
            durationYears = "3 Years",
            degreeType = "Undergraduate",
            requiredQualification = "Class 12 Science (PCB)",
            avgFeePerYear = "₹30,000 - ₹65,000 / year",
            skillsLearned = listOf("Molecular Biology", "Genetics", "Bioinformatics", "Microbiology", "Lab Instrumentation"),
            careerPaths = listOf("Biotech Research Assistant", "Quality Control Analyst", "Clinical Research Associate", "Bioinformatics Specialist"),
            description = "Interdisciplinary science program combining biology, chemistry, and technology for medical, agricultural, and industrial applications."
        ),
        Course(
            id = "crs_10",
            name = "ITI Computer Operator & Programming Assistant (COPA)",
            category = "ITI",
            durationYears = "1 Year",
            degreeType = "Certificate",
            requiredQualification = "Class 10 (SSC)",
            avgFeePerYear = "₹3,000 - ₹8,000 / year",
            skillsLearned = listOf("Office Automation", "Basic Python", "Tally", "Network Setup", "Cyber Hygiene"),
            careerPaths = listOf("Data Entry Operator", "Office Automation Assistant", "Computer Lab Attendant", "Junior IT Clerk"),
            description = "National Council for Vocational Training certified 1-year skill program for quick employment in government and private offices."
        )
    )

    val collegesList = listOf(
        College(
            id = "col_1",
            name = "Fergusson College (Autonomous)",
            shortName = "Fergusson, Pune",
            district = "Pune",
            taluka = "Haveli",
            location = "FC Road, Shivajinagar, Pune",
            collegeType = "Autonomous",
            affiliation = "Savitribai Phule Pune University",
            courseIds = listOf("crs_1", "crs_4", "crs_6", "crs_7", "crs_9"),
            studentCapacity = 4500,
            feeRange = "₹12,000 - ₹45,000 / yr",
            rating = 4.8,
            facilities = listOf("Central Digital Library", "Advanced CS Labs", "Hostel", "Sports Complex", "Wi-Fi Campus", "Placement Cell", "Earn & Learn Hub"),
            description = "Established in 1885, Fergusson College is one of Maharashtra's premier autonomous institutions known for academic excellence and innovation."
        ),
        College(
            id = "col_2",
            name = "COEP Technological University (COEP Tech)",
            shortName = "COEP Tech, Pune",
            district = "Pune",
            taluka = "Haveli",
            location = "Shivajinagar, Pune",
            collegeType = "Government / Public University",
            affiliation = "Unitary Public University",
            courseIds = listOf("crs_2", "crs_8"),
            studentCapacity = 3800,
            feeRange = "₹85,000 - ₹1,20,000 / yr",
            rating = 4.9,
            facilities = listOf("Robotics Lab", "Supercomputing Center", "Incubation Center", "Hostel", "Library", "Research Labs"),
            description = "Asia's third oldest engineering institution with world-class technical infrastructure, high placement rates, and active alumni network."
        ),
        College(
            id = "col_3",
            name = "Savitribai Phule Pune University (SPPU Campus)",
            shortName = "SPPU Campus, Pune",
            district = "Pune",
            taluka = "Haveli",
            location = "Ganeshkhind, Pune",
            collegeType = "State University Campus",
            affiliation = "Savitribai Phule Pune University",
            courseIds = listOf("crs_1", "crs_2", "crs_6", "crs_8", "crs_9"),
            studentCapacity = 8500,
            feeRange = "₹15,000 - ₹60,000 / yr",
            rating = 4.8,
            facilities = listOf("Jayakar Central Library", "High-Performance Computing", "E-Content Studio", "Earn & Learn Scheme", "Sports Ground"),
            description = "'Oxford of the East', SPPU offers landmark postgraduate and undergraduate research programs across 41 university departments."
        ),
        College(
            id = "col_4",
            name = "Government Polytechnic Pune",
            shortName = "GP Pune",
            district = "Pune",
            taluka = "Haveli",
            location = "University Road, Shivajinagar, Pune",
            collegeType = "Government",
            affiliation = "MSBTE Mumbai",
            courseIds = listOf("crs_3", "crs_10"),
            studentCapacity = 2200,
            feeRange = "₹8,000 - ₹18,000 / yr",
            rating = 4.6,
            facilities = listOf("Technical Workshops", "Cad Labs", "Government Hostel", "Scholarship Guidance Cell"),
            description = "Premier government polytechnic institute providing affordable diploma education with excellent state-level placements."
        ),
        College(
            id = "col_5",
            name = "Veermata Jijabai Technological Institute (VJTI)",
            shortName = "VJTI, Mumbai",
            district = "Mumbai City",
            taluka = "Dadar",
            location = "Matunga, Mumbai",
            collegeType = "Autonomous Government Aided",
            affiliation = "Mumbai University",
            courseIds = listOf("crs_2", "crs_3", "crs_8"),
            studentCapacity = 3200,
            feeRange = "₹82,000 - ₹1,15,000 / yr",
            rating = 4.8,
            facilities = listOf("High-Tech Labs", "Digital Innovation Hub", "Boys & Girls Hostel", "Placement Cell"),
            description = "Landmark engineering college in Mumbai renowned for research, industrial collaborations, and prestigious alumni."
        ),
        College(
            id = "col_6",
            name = "College of Agriculture Pune (MPKV Campus)",
            shortName = "Agri College, Pune",
            district = "Pune",
            taluka = "Haveli",
            location = "Shivajinagar, Pune",
            collegeType = "Government Aided",
            affiliation = "Mahatma Phule Krishi Vidyapeeth, Rahuri",
            courseIds = listOf("crs_5"),
            studentCapacity = 1200,
            feeRange = "₹22,000 - ₹38,000 / yr",
            rating = 4.7,
            facilities = listOf("Experimental Research Farm", "Soil Testing Lab", "Greenhouse", "Agri Incubation Cell"),
            description = "One of India's oldest agricultural colleges pioneering modern farming tech, organic research, and agribusiness mentorship."
        ),
        College(
            id = "col_7",
            name = "Government College of Engineering, Chhatrapati Sambhajinagar",
            shortName = "GECA, Sambhajinagar",
            district = "Chhatrapati Sambhajinagar",
            taluka = "Sambhajinagar",
            location = "Osmanpura, Sambhajinagar",
            collegeType = "Autonomous Government",
            affiliation = "Dr. Babasaheb Ambedkar Marathwada University",
            courseIds = listOf("crs_2", "crs_3", "crs_8"),
            studentCapacity = 2600,
            feeRange = "₹65,000 - ₹95,000 / yr",
            rating = 4.6,
            facilities = listOf("Computing Center", "Auditorium", "Government Hostel", "Wi-Fi Campus", "Skill Development Hub"),
            description = "Top autonomous government engineering college serving students in the Marathwada region with high academic standards."
        ),
        College(
            id = "col_8",
            name = "Visvesvaraya National Institute of Technology (VNIT)",
            shortName = "VNIT, Nagpur",
            district = "Nagpur",
            taluka = "Nagpur Urban",
            location = "South Ambazari Road, Nagpur",
            collegeType = "Government / Institute of National Importance",
            affiliation = "Autonomous NIT",
            courseIds = listOf("crs_2", "crs_8"),
            studentCapacity = 4200,
            feeRange = "₹1,10,000 - ₹1,45,000 / yr",
            rating = 4.9,
            facilities = listOf("Advanced Research Hub", "Supercomputing Lab", "Sports Complex", "10 Hostels", "Central Library"),
            description = "National Institute of Technology in Vidarbha providing top-tier technological education and multi-disciplinary research."
        )
    )

    val scholarshipsList = listOf(
        Scholarship(
            id = "sch_1",
            name = "Rajarshi Chhatrapati Shahu Maharaj Shikshan Shulkh Shishyavrutti Yojna (EBC)",
            provider = "Department of Higher & Technical Education, Govt. of Maharashtra",
            categoryTag = "Government",
            matchPercentage = 94,
            estimatedBenefit = "50% to 100% Tuition Fee Waiver (Up to ₹50,000/yr)",
            deadline = "31 Aug 2026",
            maxIncome = "₹8,000,000 / year",
            minPercentage = 50.0,
            requiredDocuments = listOf("Income Certificate (Tehsildar)", "Domicile Certificate of Maharashtra", "CAP Allotment Letter / College ID", "Mark sheet of previous year", "Aadhaar Linked Bank Passbook"),
            whyYouMatch = listOf("✓ Domiciled resident of Maharashtra State", "✓ Enrolled in recognized Undergraduate course (B.Sc. CS)", "✓ Annual family income is within ₹2.5 Lakh limit", "✓ Secured >50% aggregate marks in HSC"),
            missingInfo = listOf("⚠ Upload latest valid Income Certificate for current financial year"),
            description = "Premier state scheme providing 50% tuition and exam fee reimbursement for Economically Backward Class (EBC/EWS) students pursuing higher education."
        ),
        Scholarship(
            id = "sch_2",
            name = "Post Matric Scholarship for OBC / VJNT / SBC Students",
            provider = "Vimukta Jati, Nomadic Tribes, OBC & SBC Welfare Dept, Govt. of Maharashtra",
            categoryTag = "Category Based",
            matchPercentage = 88,
            estimatedBenefit = "100% Tuition Waiver + Monthly Maintenance Allowance",
            deadline = "15 Sep 2026",
            maxIncome = "₹1,50,000 - ₹8,000,000 / year",
            minPercentage = 0.0,
            requiredDocuments = listOf("Caste Certificate", "Caste Validity Certificate", "Income Certificate", "Ration Card", "College Marksheet"),
            whyYouMatch = listOf("✓ Maharashtra Domicile", "✓ Valid Category Eligibility", "✓ Pursuing Post-Matric Professional/Degree Course"),
            description = "Financial assistance covering 100% tuition fees, exam fees, and monthly hostel maintenance allowance for eligible reserved category students."
        ),
        Scholarship(
            id = "sch_3",
            name = "Dr. Punjabrao Deshmukh Vastigruh Nirvah Bhatta Yojna (Hostel Allowance)",
            provider = "Directorate of Higher Education (DHE), Maharashtra",
            categoryTag = "Income Based",
            matchPercentage = 91,
            estimatedBenefit = "₹30,000 / year (MMR/Pune) or ₹20,000 / year (Other districts)",
            deadline = "25 Aug 2026",
            maxIncome = "₹8,000,000 / year",
            minPercentage = 50.0,
            requiredDocuments = listOf("Hostel Registered Certificate / Rent Agreement", "Income Certificate", "Parent Registered Landholding Certificate (if child of registered farmer)", "College Admission Receipt"),
            whyYouMatch = listOf("✓ Enrolled in Pune District (High allowance tier)", "✓ Children of Registered Farmers / Alpabhudharak", "✓ Admitted under EBC scheme"),
            missingInfo = listOf("⚠ Upload Hostel Rent Agreement / Registered Warden Certificate"),
            description = "Dedicated maintenance allowance for hosteller students from rural Maharashtra studying in metro cities like Pune, Mumbai, Nagpur, and Sambhajinagar."
        ),
        Scholarship(
            id = "sch_4",
            name = "Central Sector Scheme of Scholarships for College & University Students (NSP)",
            provider = "Ministry of Education, Government of India",
            categoryTag = "Merit Based",
            matchPercentage = 85,
            estimatedBenefit = "₹12,000 / year for UG (3 Years) + ₹20,000 / year for PG",
            deadline = "10 Oct 2026",
            maxIncome = "₹4,50,000 / year",
            minPercentage = 80.0,
            requiredDocuments = listOf("HSC 80+ percentile mark sheet", "Income Certificate", "Bank Account Details", "Student Bonafide Certificate"),
            whyYouMatch = listOf("✓ Secured >80% in HSC State Board Exams", "✓ Pursuing regular full-time undergraduate course"),
            description = "Merit-cum-means scholarship awarded to top 20th percentile scorers in Class 12 board examinations pursuing higher education."
        ),
        Scholarship(
            id = "sch_5",
            name = "Savitribai Phule Krutagnyata & Girls Higher Education Grant",
            provider = "Department of Women & Child Development, Maharashtra",
            categoryTag = "Women",
            matchPercentage = 80,
            estimatedBenefit = "₹15,000 / year + Free Skill Development Voucher",
            deadline = "05 Sep 2026",
            maxIncome = "₹2,50,000 / year",
            minPercentage = 60.0,
            requiredDocuments = listOf("Girl Student Identification", "Domicile Certificate", "College Bonafide", "Marksheet"),
            whyYouMatch = listOf("✓ Domicile of Maharashtra", "✓ Pursuing higher technical education"),
            description = "Special grant empowering female students in Maharashtra to pursue higher studies in STEM and professional fields without financial hardship."
        ),
        Scholarship(
            id = "sch_6",
            name = "Tata Trust Higher Education Grant for STEM & Tech Students",
            provider = "Tata Trusts Foundation",
            categoryTag = "Merit Based",
            matchPercentage = 89,
            estimatedBenefit = "Up to ₹60,000 / year (Tuition & Book Grant)",
            deadline = "18 Sep 2026",
            maxIncome = "₹6,000,000 / year",
            minPercentage = 75.0,
            requiredDocuments = listOf("College Fee Receipt", "Semester Marksheets", "Parent Income Tax Return / Salary Slip", "SOP Essay"),
            whyYouMatch = listOf("✓ Enrolled in STEM field (B.Sc Computer Science / Tech)", "✓ Academic aggregate above 80%"),
            description = "Prestigious philanthropic trust grant supporting meritorious students with demonstrated passion in technology and science."
        )
    )

    val opportunitiesList = listOf(
        Opportunity(
            id = "opp_1",
            title = "Computer Lab & Network Assistant",
            organization = "Fergusson College Computer Science Dept.",
            district = "Pune",
            taluka = "Haveli",
            location = "Shivajinagar, Pune",
            distanceKm = 1.2,
            category = "Campus Work",
            workType = "On-site",
            earnings = "₹8,000 - ₹11,000 / month",
            requiredSkills = listOf("Linux", "C/C++", "Networking Fundamentals", "PC Hardware"),
            duration = "6 Months (12 hrs/week)",
            matchPercentage = 92,
            postedTime = "2 hours ago",
            applicantCount = 14,
            description = "Assist department lab administrators in setting up Linux OS environments, managing student terminal accounts, and supervising lab sessions."
        ),
        Opportunity(
            id = "opp_2",
            title = "Cybersecurity Operations Junior Intern",
            organization = "CyberShield Solutions India",
            district = "Pune",
            taluka = "Haveli",
            location = "Kharadi IT Park / Remote Hybrid",
            distanceKm = 6.5,
            category = "Internship",
            workType = "Hybrid",
            earnings = "₹12,000 - ₹16,000 / month",
            requiredSkills = listOf("Python", "Linux Administration", "Cybersecurity Basics", "Networking"),
            duration = "3 Months",
            matchPercentage = 95,
            postedTime = "Yesterday",
            applicantCount = 28,
            description = "Hands-on threat monitoring internship working alongside SOC analysts. Learn log analysis, network scanning tools, and incident response basics."
        ),
        Opportunity(
            id = "opp_3",
            title = "Digital Library & E-Content Digitization Executive",
            organization = "Jayakar Library, SPPU Pune",
            district = "Pune",
            taluka = "Haveli",
            location = "University Campus, Ganeshkhind, Pune",
            distanceKm = 2.8,
            category = "Earn & Learn Scheme",
            workType = "On-site",
            earnings = "₹6,500 - ₹9,000 / month",
            requiredSkills = listOf("Data Entry", "Document Scanning", "SQL Basics", "Office Suite"),
            duration = "Academic Semester (10 hrs/wk)",
            matchPercentage = 87,
            postedTime = "3 days ago",
            applicantCount = 19,
            description = "Part of Maharashtra Govt Earn & Learn scheme. Catalog rare manuscripts, index research papers, and maintain digital library search databases."
        ),
        Opportunity(
            id = "opp_4",
            title = "Python & Web Tech Tutor (Class 11 & 12 Students)",
            organization = "GyanSetu Academy",
            district = "Pune",
            taluka = "Haveli",
            location = "Kothrud, Pune",
            distanceKm = 3.5,
            category = "Teaching/Tutoring",
            workType = "Part-Time",
            earnings = "₹10,000 - ₹14,000 / month",
            requiredSkills = listOf("Python", "HTML/CSS", "Communication", "Teaching"),
            duration = "Flexible Evening Hours",
            matchPercentage = 89,
            postedTime = "4 days ago",
            applicantCount = 9,
            description = "Teach introductory Python programming and Web Design to HSC Science & CS students in small interactive batches."
        ),
        Opportunity(
            id = "opp_5",
            title = "Smart City Digital Infrastructure Survey Associate",
            organization = "Pune Municipal Corporation (PMC Project)",
            district = "Pune",
            taluka = "Haveli",
            location = "Multiple Wards, Pune",
            distanceKm = 4.0,
            category = "Event Work",
            workType = "On-site",
            earnings = "₹800 / day (Weekend Work)",
            requiredSkills = listOf("Mobile App Data Collection", "Marathi Communication", "GPS Mapping"),
            duration = "4 Weekends",
            matchPercentage = 84,
            postedTime = "5 days ago",
            applicantCount = 42,
            description = "Field data collection project surveying public Wi-Fi access points and digital kiosks across Pune city wards using mobile GIS tools."
        ),
        Opportunity(
            id = "opp_6",
            title = "Junior Linux & Cloud Support Associate",
            organization = "HostCloud India Tech",
            district = "Mumbai Suburban",
            taluka = "Andheri",
            location = "Andheri East / Full Remote",
            distanceKm = 0.0,
            category = "Freelance",
            workType = "Remote",
            earnings = "₹10,000 - ₹15,000 / month",
            requiredSkills = listOf("Linux", "Bash Scripting", "Networking Fundamentals", "Python"),
            duration = "Part-Time Flexible",
            matchPercentage = 91,
            postedTime = "1 week ago",
            applicantCount = 33,
            description = "Monitor Linux cloud server uptime, configure SSH access keys, and assist senior DevOps engineers with automated backup scripts."
        )
    )

    val skillsList = listOf(
        SkillItem(
            id = "sk_1",
            title = "Python Programming",
            category = "Programming",
            level = "Intermediate",
            learningResources = listOf("Python Official Docs", "Automate the Boring Stuff with Python", "NPTEL Python Course"),
            recommendedCourses = listOf("B.Sc Computer Science", "B.Tech Engineering", "BCA"),
            relatedJobs = listOf("Software Developer", "Data Analyst", "Cybersecurity Specialist", "AI Developer"),
            relatedCertifications = listOf("Python Institute PCEP", "PCAP Certified Associate"),
            description = "Essential language for data analysis, web backends, automation scripts, and cybersecurity tool building."
        ),
        SkillItem(
            id = "sk_2",
            title = "Cybersecurity Fundamentals & SOC Operations",
            category = "Cybersecurity",
            level = "Beginner to Intermediate",
            learningResources = listOf("TryHackMe Pre-Security Path", "NPTEL Information Security", "Wireshark Network Analysis"),
            recommendedCourses = listOf("B.Tech Cyber Security", "B.Sc Computer Science"),
            relatedJobs = listOf("SOC Analyst", "Information Security Officer", "Ethical Hacker"),
            relatedCertifications = listOf("CompTIA Security+", "EC-Council CEH", "ISC2 Certified in Cybersecurity"),
            description = "Learn how to defend computer networks, analyze packet captures, configure firewalls, and detect malicious system activity."
        ),
        SkillItem(
            id = "sk_3",
            title = "Linux Administration & Bash Scripting",
            category = "Cloud Computing",
            level = "Intermediate",
            learningResources = listOf("Linux Journey", "Red Hat System Administration Basics", "OverTheWire Bandit"),
            recommendedCourses = listOf("B.Sc Computer Science", "Diploma IT", "BCA"),
            relatedJobs = listOf("System Administrator", "DevOps Engineer", "Cloud Engineer"),
            relatedCertifications = listOf("RHCSA (Red Hat Certified System Administrator)", "Linux Professional Institute LPIC-1"),
            description = "Master command-line efficiency, file permissions, process management, shell scripts, and Linux server management."
        ),
        SkillItem(
            id = "sk_4",
            title = "English Business Communication & Public Speaking",
            category = "Communication",
            level = "Intermediate",
            learningResources = listOf("IELTS Speaking Guide", "Toastmasters Maharashtra", "Technical Writing Workshop"),
            recommendedCourses = listOf("All Undergraduate & Diploma Degrees"),
            relatedJobs = listOf("Technical Consultant", "Project Manager", "PR Specialist", "Media Executive"),
            relatedCertifications = listOf("Cambridge Business English Certificate"),
            description = "Develop crisp professional email drafting, presentation confidence, interview articulate expression, and group discussion fluency."
        ),
        SkillItem(
            id = "sk_5",
            title = "Agri-Tech & Internet of Things (IoT)",
            category = "AgTech",
            level = "Beginner",
            learningResources = listOf("Arduino Soil Sensors Guide", "Smart Farming Basics", "PM Krishi Tech Hub"),
            recommendedCourses = listOf("B.Sc Agriculture", "B.Tech Agri Engineering"),
            relatedJobs = listOf("Agri-Tech Consultant", "Precision Farming Specialist"),
            relatedCertifications = listOf("Maharashtra Agri-Tech Innovator Certificate"),
            description = "Combine sensor hardware, soil moisture telemetry, and smart irrigation logic to revolutionize farming productivity."
        )
    )

    val careerRoadmaps = listOf(
        CareerPath(
            id = "car_1",
            title = "Cybersecurity Analyst",
            overview = "Protect organization networks, endpoints, and cloud assets from cyber threats, malware, and unauthorized breaches.",
            requiredEducation = "B.Sc. Computer Science / B.Tech Cyber Security / BCA / Diploma IT",
            requiredSkills = listOf("Linux", "Python", "Networking (TCP/IP)", "Wireshark", "SIEM Monitoring", "Security+"),
            suggestedCertifications = listOf("CompTIA Security+", "ISC2 CC", "Certified Ethical Hacker (CEH)"),
            typicalRoles = listOf("Junior SOC Analyst", "Incident Responder", "Vulnerability Auditor", "Security Architect"),
            roadmapSteps = listOf("Student (B.Sc CS)", "Master Linux & TCP/IP Networking", "Learn Python & Security Tooling", "Complete TryHackMe / Security+", "Build Security Home Lab Projects", "Internship at SOC / IT Firm", "Full-Time Cybersecurity Analyst")
        ),
        CareerPath(
            id = "car_2",
            title = "Cloud & DevOps Engineer",
            overview = "Architect resilient cloud environments on AWS/Azure, automate deployment pipelines, and ensure 99.99% system availability.",
            requiredEducation = "B.Tech Engineering / B.Sc Computer Science / BCA",
            requiredSkills = listOf("Linux", "Docker", "Kubernetes", "AWS / Azure", "CI/CD Pipelines", "Python/Go"),
            suggestedCertifications = listOf("AWS Certified Solutions Architect", "Docker Certified Associate"),
            typicalRoles = listOf("DevOps Intern", "Cloud Support Engineer", "Site Reliability Engineer"),
            roadmapSteps = listOf("Student", "Master Linux Terminal & Bash", "Learn Docker Containers & Git", "Deploy Web App on AWS Free Tier", "Build CI/CD Pipeline Project", "Cloud Support Internship", "DevOps Engineer")
        ),
        CareerPath(
            id = "car_3",
            title = "Agri-Tech Entrepreneur / Consultant",
            overview = "Bridge technology and agriculture to boost crop yield, optimize supply chain logistics, and implement sustainable soil care.",
            requiredEducation = "B.Sc. Agriculture / B.Tech Agri Engineering / B.Com Agribusiness",
            requiredSkills = listOf("Agronomy", "Soil Science", "IoT Sensors", "Supply Chain Management", "Agri-Finance"),
            suggestedCertifications = listOf("Certified Agri-Tech Specialist (NABARD / MPKV)"),
            typicalRoles = listOf("Agri Consultant", "Precision Farm Operations Manager", "Agri-Startup Founder"),
            roadmapSteps = listOf("B.Sc Agriculture", "Learn Precision Sensor Tech", "Field Survey Internship", "Build Agri-Tech Demonstration", "Agri-Tech Startup Incubation")
        )
    )

    val communityPosts = listOf(
        CommunityPost(
            id = "post_1",
            authorName = "Aniket Deshmukh",
            authorRole = "Final Year B.Tech, COEP Tech Pune",
            category = "Scholarship Help",
            timeAgo = "3 hours ago",
            title = "Tips for MahaDBT Income Certificate verification at College Desk!",
            content = "For everyone applying for the Rajarshi Shahu Maharaj Tuition Fee Scholarship: Make sure your Tehsildar income certificate is issued for the 2025-26/2026-27 financial year! Many student applications got sent back last week because of previous year certificates. Also double check that your bank account is linked with Aadhaar NPCI mapper!",
            upvotes = 142,
            commentsCount = 28,
            isUpvoted = true
        ),
        CommunityPost(
            id = "post_2",
            authorName = "Pooja Shinde",
            authorRole = "B.Sc CS, SPPU Campus",
            category = "CS Students",
            timeAgo = "6 hours ago",
            title = "Organizing a free Cybersecurity & Linux hands-on workshop in Pune next Saturday!",
            content = "Hey everyone! We are hosting a 3-hour weekend peer study group at Fergusson College Computer Lab covering Wireshark packet analysis, SSH key security, and basic Bash scripting. DM if you want to join our WhatsApp learning group!",
            upvotes = 98,
            commentsCount = 19
        ),
        CommunityPost(
            id = "post_3",
            authorName = "Siddharth Kadam",
            authorRole = "Junior IT Associate",
            category = "Pune Opportunities",
            timeAgo = "1 day ago",
            title = "Part-time Earn & Learn opportunities at PMC Smart Kiosks - Very good experience!",
            content = "I worked on the PMC Smart City ward survey last month. It paid ₹800 per day on weekends and gave great exposure to GIS mapping tools. Strongly recommend fellow students to apply on the Earn & Learn tab here on MSC!",
            upvotes = 76,
            commentsCount = 11
        )
    )

    val deadlinesList = listOf(
        DeadlineItem(
            id = "dl_1",
            title = "MahaDBT Rajarshi Shahu Maharaj Scholarship",
            category = "Scholarship",
            dateString = "31 Aug 2026",
            urgencyState = "Closing Soon",
            isReminded = true,
            detailNotes = "Submit income certificate and bonafide before college verification window closes."
        ),
        DeadlineItem(
            id = "dl_2",
            title = "Dr. Punjabrao Deshmukh Hostel Maintenance Scheme",
            category = "Scholarship",
            dateString = "25 Aug 2026",
            urgencyState = "Closing Soon",
            isReminded = true,
            detailNotes = "Hostel agreement and parent farmer proof required."
        ),
        DeadlineItem(
            id = "dl_3",
            title = "Computer Lab Assistant Campus Work Application",
            category = "Opportunity",
            dateString = "20 Aug 2026",
            urgencyState = "This Week",
            isReminded = false,
            detailNotes = "12 vacancies at Fergusson College CS Department."
        ),
        DeadlineItem(
            id = "dl_4",
            title = "Cybersecurity Junior Internship Screening",
            category = "Opportunity",
            dateString = "28 Aug 2026",
            urgencyState = "Closing Soon",
            isReminded = false,
            detailNotes = "Shortlisting based on Linux & Python skills."
        ),
        DeadlineItem(
            id = "dl_5",
            title = "Central Sector NSP Scholarship Renewal",
            category = "Scholarship",
            dateString = "10 Oct 2026",
            urgencyState = "This Month",
            isReminded = false,
            detailNotes = "For students with HSC >80% percentile."
        )
    )

    val notificationsList = listOf(
        NotificationItem(
            id = "notif_1",
            title = "🎯 94% Scholarship Match Found!",
            message = "You qualify for the Rajarshi Chhatrapati Shahu Maharaj EBC Tuition Fee Waiver up to ₹50,000/yr.",
            timeAgo = "10 mins ago",
            category = "Match",
            isRead = false
        ),
        NotificationItem(
            id = "notif_2",
            title = "📍 New Earn & Learn Opportunity in Pune",
            message = "Fergusson College posted 'Computer Lab Assistant' paying ₹8,000-₹11,000/month near you.",
            timeAgo = "2 hours ago",
            category = "Opportunity",
            isRead = false
        ),
        NotificationItem(
            id = "notif_3",
            title = "⏰ Deadline Approaching",
            message = "MahaDBT Scholarship verification deadline is in 18 days (31 Aug 2026). Check required documents.",
            timeAgo = "1 day ago",
            category = "Deadline",
            isRead = true
        ),
        NotificationItem(
            id = "notif_4",
            title = "🚀 Profile Improvement Suggestion",
            message = "Add your latest Income Certificate & Skills to boost profile strength from 82% to 95%.",
            timeAgo = "2 days ago",
            category = "System",
            isRead = true
        )
    )
}
