-- =============================================================================
-- DICE App - Real DICE Seed Data & Sample Cleanup
-- Keeps only real DICE data (dice_members + 12 Hall of Fame achievements)
-- and removes any previously inserted placeholder sample rows.
-- =============================================================================

-- 0. Remove sample placeholder rows if an earlier seed was executed
delete from public.notifications where id in ('not-m1', 'not-1', 'not-2', 'not-3', 'not-4', 'not-5');
delete from public.opportunities where id in ('opp-1', 'opp-2', 'opp-3', 'opp-4', 'opp-5', 'opp-6', 'opp-expired');
delete from public.projects where id in ('prj-1', 'prj-2', 'prj-3');
delete from public.events where id in ('evt-1', 'evt-2', 'evt-3', 'evt-4', 'evt-m1', 'evt-5', 'evt-6', 'evt-7');
delete from public.announcements where id in ('ann-m1', 'ann-m2', 'ann-0', 'ann-1', 'ann-2', 'ann-3', 'ann-4');

-- 1. DICE Members Allowlist (grants exclusive Lab Hub member mode)
insert into public.dice_members (email, role, track, added_by)
values
    ('sehjalsaxena@chitkara.edu.in', 'Team Lead', 'Robotics & Embedded', 'Admin Seed'),
    ('sambhav@chitkara.edu.in', 'Member', 'IoT & Edge AI', 'Admin Seed'),
    ('deepak@chitkara.edu.in', 'Member', 'Hardware & VLSI', 'Admin Seed')
on conflict (email) do nothing;

-- 2. Open Student Build Tracks (8 Active Tracks)
insert into public.projects (id, title, domain, lead_name, description, tech_stack, is_open_for_applications)
values
    (
        'prj-track-01',
        'Autonomous Grass Cutter',
        'Track 01',
        'DICE Lab',
        'Robotics & autonomous navigation build track inside the DICE lab.',
        array['Robotics', 'Embedded Systems'],
        true
    ),
    (
        'prj-track-02',
        'Drone-Based Campus Survey',
        'Track 02',
        'DICE Lab',
        'Aerial mapping, telemetry, and computer vision survey track.',
        array['Drones', 'Computer Vision'],
        true
    ),
    (
        'prj-track-03',
        'E-Bike BLDC Motor Installation',
        'Track 03',
        'DICE Lab',
        'EV powertrain, BLDC motor controller, and battery integration track.',
        array['EV Powertrain', 'Hardware'],
        true
    ),
    (
        'prj-track-04',
        'Voice-Controlled Wheelchair',
        'Track 04',
        'DICE Lab',
        'Assistive mobility hardware with voice command and safety sensors.',
        array['Assistive IoT', 'Embedded C'],
        true
    ),
    (
        'prj-track-05',
        'Smart Voice-Controlled Curtains',
        'Track 05',
        'DICE Lab',
        'Home/lab automation actuator and voice-interface build track.',
        array['IoT', 'Actuators'],
        true
    ),
    (
        'prj-track-06',
        'Smart Interacting Humanoid',
        'Track 06',
        'DICE Lab',
        'Interactive humanoid robotics, speech, and gesture control track.',
        array['Robotics', 'Edge AI'],
        true
    ),
    (
        'prj-track-07',
        'Smart Vending Machine',
        'Track 07',
        'DICE Lab',
        'Automated dispensing mechanics, UPI/QR flow, and inventory telemetry.',
        array['Mechatronics', 'IoT'],
        true
    ),
    (
        'prj-track-08',
        'DICE Mobile App',
        'Track 08',
        'DICE Lab',
        'Android Jetpack Compose, Supabase backend, and admin web dashboard.',
        array['Kotlin Compose', 'Supabase'],
        true
    )
on conflict (id) do nothing;

-- 3. Real DICE Achievements / Hall of Fame
insert into public.achievements (
    id, title, category, date_label, team_or_winner, description, is_featured
)
values
    (
        'ach-plinth-2025',
        '1st Position · Plinth 2025 SUST-AIN-A-THON',
        'COMPETITIONS',
        'Jan 2025',
        'DICE Team · LNMIIT Jaipur',
        'Representing DICE Chitkara University at LNMIIT Jaipur (24–26 Jan 2025), the student team secured 1st Position in the sustainability & innovation track.',
        true
    ),
    (
        'ach-sih-2026',
        'Internal Smart India Hackathon (SIH) 2026',
        'HACKATHONS',
        'Sep 2026',
        'DICE · Chitkara University',
        'Organized Internal SIH 2026 on 12 September 2026 with 1,206 interdisciplinary student innovators across departments.',
        true
    ),
    (
        'ach-sih-2025',
        'Internal Smart India Hackathon (SIH) 2025',
        'HACKATHONS',
        'Sep 2025',
        'DICE x Institute Innovation Council',
        'Three-day Internal SIH (23–25 Sep 2025) across CSE, ECE, EE, BBA, BCA & Design with 1,800 participants.',
        false
    ),
    (
        'ach-iit-jodhpur-2026',
        '3rd Position · IIT Jodhpur EdTech Showcase',
        'COMPETITIONS',
        'Jan 2026',
        'DICE Team · IIT Jodhpur',
        'Competed against national teams at IIT Jodhpur over a 72-hour showcase and earned 3rd Position for interdisciplinary innovation.',
        true
    ),
    (
        'ach-iit-mandi-2026',
        'IIT Mandi Xpecto 2026 & IIT Roorkee Cognizance',
        'COMPETITIONS',
        'Mar 2026',
        '15-Student DICE Contingent',
        'From 13–15 March 2026, a 15-member DICE contingent competed in WedTech Hackathon, Messier Marathon, and Cognizance ''26.',
        false
    ),
    (
        'ach-grant-farming',
        'AI-Driven Precision Farming with IoT & GIS',
        'AWARDS',
        'Ongoing',
        'Mentor: Dr. Rajneesh Talwar',
        'Funded by Awadh IIT Ropar-TIF (₹6,50,000) under Dr. Rajneesh Talwar to build AI-driven precision agriculture telemetry combining IoT sensors and GIS mapping.',
        true
    ),
    (
        'ach-grant-newgen',
        'NewGen IEDC Seed Grants (E-Bike, Cold Storage, Wheelchair)',
        'AWARDS',
        'Completed & Ongoing',
        'Mentor: Dr. Rajneesh Talwar',
        'Three hardware prototypes funded by NewGen IEDC under Dr. Rajneesh Talwar: E-Bike (₹2,00,000), Cold Storage (₹1,50,000), and Smart Wheelchair (₹1,50,000).',
        false
    ),
    (
        'ach-patents-2026',
        '20 Patents & 9 Research Publications',
        'MILESTONES',
        '2023 – 2026',
        'DICE Faculty & Student Inventors',
        '20 published/filed patents and 9 indexed research publications across IoT, EVs, and Edge AI with QPS peaking at 99.33.',
        false
    ),
    (
        'ach-sap-hackfest',
        'SAP National Hackfest ''24 Regional Round',
        'COLLABORATIONS',
        'Apr 2024',
        'DICE x SAP University Alliances',
        'Hosted on 23 April 2024 at Exploretorium with 97 teams (~380 students) across Disaster Management, Green Credits, and Renewable Energy.',
        false
    ),
    (
        'ach-shopclues',
        'Smart Cataloging Hackathon with Shopclues',
        'COLLABORATIONS',
        '2024',
        'DICE Explore Lab x Shopclues',
        'Two-day digital cataloging hackathon mentored by Shopclues industry engineers and Dr. Rajneesh Talwar.',
        false
    ),
    (
        'ach-ppcb-2023',
        'Waste Reduction Hackathon with PPCB',
        'COLLABORATIONS',
        '2023',
        'DICE x Punjab Pollution Control Board',
        '2-day sustainability hackathon with PPCB engineers awarding winners across water contamination and PET plastic degradation tracks.',
        false
    ),
    (
        'ach-legacy-wins',
        '15+ National Podium Finishes (2022 – 2025)',
        'COMPETITIONS',
        '2022 – 2025',
        'DICE Competition Squads',
        'Podiums at TechQuake, Hack IT Sapiens Jaipur, IIT Ropar, FITT-IIT Delhi, IISF Bhopal, Swach Challenge MoHUA, CURIN Agro Expo & CentuRITon.',
        false
    )
on conflict (id) do nothing;

-- 4. Complete 56 Past Events from DICE Chronicle (dice-website/chronicle)
insert into public.events (
    id, title, description, category, status, date_label, time_label, venue, organizer,
    registration_deadline, registration_url, is_featured, is_members_only, highlights, outcomes
)
values
    ('past-evt-20', 'Cloud Computing and Its Applications', 'The Department of Interdisciplinary Courses in Engineering (DICE), Chitkara University, organized a webinar on “Cloud Computing and Its Applications” on 28 March 2026. The session was delivered by Shashank Tripathi, Technical Trainer at PyNet Labs, Gurugram, Haryana.

The webinar witnessed enthusiastic participation from students and faculty members across various disciplines. During the session, the expert provided a comprehensive overview of cloud computing, highlighting its importance in modern computing environments.

He explained why cloud computing is widely adopted, emphasizing benefits such as cost efficiency, scalability, flexibility, reliability, and on-demand self-service. The session covered cloud computing services delivered over the internet, supported by real-world examples to help participants understand its relevance in daily life.

The expert elaborated on various cloud service models, including Infrastructure as a Service (IaaS), Platform as a Service (PaaS), and Software as a Service (SaaS), along with development models. Further, different cloud deployment models were discussed, including public cloud, private cloud, hybrid cloud, and community cloud, explaining their features and use cases.

The speaker also provided insights into career opportunities in cloud computing, discussing various job roles such as Cloud Engineer, Cloud Developer, SysOps Administrator, Cloud Architect, DevOps Engineer, Cloud Security Engineer, and Data Engineer, along with their average salary ranges in India. Additionally, the session included guidance on industry-recognized certifications such as AWS Certification.

The expert also shared useful learning resources and platforms related to Amazon Web Services and Microsoft Azure, enabling participants to explore hands-on practice and further skill development in cloud technologies. He also demonstrated how to host a web service using a Linux operating system and deploy a website on the cloud, providing practical exposure to real-world implementation.

An interactive question-and-answer session was conducted, where participants actively engaged with the speaker, raising queries related to cloud concepts, tools, and career opportunities. The event was aligned with SDG 4 (Quality Education), SDG 5 (Gender Equality), SDG 9 (Industry, Innovation and Infrastructure), and SDG 17 (Partnerships for the Goals), promoting knowledge sharing, inclusivity, innovation, and collaborative learning among participants.', 'WORKSHOP', 'PAST', '2026-03-28', 'Event', 'Chitkara University, Rajpura Campus', 'DICE · Chitkara University', 'Completed', '', false, false, array['Official DICE Chronicle Event', '2026-03-28'], array['Event Completed', '3 Photos']),
    ('past-evt-19', 'AI Driven Research Tools and Safety for Manuscript Writing', 'The Department of Interdisciplinary Courses in Engineering (DICE), Chitkara University, organized a webinar on “AI Driven Research Tools and Safety for Manuscript Writing” on 21 March 2026. The session was delivered by Dr.

Brijesh Mishra, Associate Professor, CMR University, Bengaluru. The webinar witnessed active participation from more than 125 participants from across India, including students, researchers, and faculty members.

During the session, the expert provided valuable insights into a wide range of research and writing tools, including Mendeley, OriginLab, LaTeX, Graph Data Extraction tools, Reuse Permission protocols, MATLAB, ChatGPT, Stealth Writer, Virtual Labs, Grammarly, and QuillBot. The session also included practical demonstrations, enabling participants to gain hands-on understanding of these tools.

An interactive question-and-answer segment was conducted, during which participants actively engaged with the expert to clarify their queries related to manuscript writing and research practices. The event was aligned with SDG 4 (Quality Education), SDG 9 (Industry, Innovation and Infrastructure), and SDG 17 (Partnerships for the Goals), fostering innovation, collaboration, and experiential learning among students and faculty members.', 'WORKSHOP', 'PAST', '2026-03-21', 'Event', 'Chitkara University, Rajpura Campus', 'DICE · Chitkara University', 'Completed', '', false, false, array['Official DICE Chronicle Event', '2026-03-21'], array['Event Completed', '3 Photos']),
    ('past-evt-18', 'Machina Inversa', 'On 13th February 2026, the Department of Interdisciplinary Courses in Engineering (DICE), in collaboration with ProtoHub Lab (Tinkerers Lab) and CUIET-AE, organized Machina Inversa—a reverse engineering event that quietly redefined what it means to be an engineer. The session invited students to look beyond polished exteriors and into the logic, circuitry, and design thinking hidden within everyday devices such as ceiling fans, induction cooktops, microwave ovens, drill machines, and even the humble optical mouse.

The session was formally initiated by Dr. Rajneesh Talwar, Dean – DICE, who addressed the participants and emphasized the importance of reverse engineering.

He highlighted how reverse engineering strengthens analytical thinking, problem-solving skills, and innovation by encouraging students to understand the practical implementation of theoretical concepts. Further Dr.Talwar explained what facilities DICE has been providing along with Projects DICE has done with the students.

The event carried a deeper message: engineering is not memorizing formulas, but cultivating the courage to question, analyze, and improve the world around us. He emphasized that DICE is more than a department—it is a mindset where disciplines intersect, ideas evolve, and innovation becomes a habit.

Machina Inversa reflected this very philosophy. The technical session was further conducted by Dr.

Anukriti Sharma, who provided detailed insights into the devices selected for the activity and explained the various components involved in reverse engineering. Through Dr.

Anukriti’s insightful explanations, machines were not merely opened—they were understood. And in that understanding, students discovered something far more powerful than mechanisms and circuits: they rediscovered the essence of engineering itself—curiosity with purpose, knowledge with application, and learning that transforms the way we see the world.

Students participated enthusiastically and showcased creativity, teamwork, and technical curiosity throughout the activity. The interactive and hands-on approach made the session highly engaging and enriched the students’ practical understanding of engineering systems while covering SDG 4,SDG 9 and SDG 12.

The workshop successfully fostered a spirit of innovation, critical thinking, and hands-on learning among students, reinforcing the importance of practical exposure in engineering education.', 'WORKSHOP', 'PAST', '2026-02-13', 'Event', 'Chitkara University, Rajpura Campus', 'DICE · Chitkara University', 'Completed', '', false, false, array['Official DICE Chronicle Event', '2026-02-13'], array['Event Completed', '8 Photos']),
    ('past-evt-17', 'Understanding Arduino for Innovations and IoT Applications', 'The Department of Interdisciplinary Courses in Engineering (DICE), Chitkara University, organized a hands-on workshop on “Understanding Arduino for Innovations and IoT Applications” on 21st February 2026 in the DICE Lab. The workshop aimed to equip budding engineers with practical exposure to embedded systems and IoT technologies.

Dr. Rajneesh Talwar, Professor and Dean, DICE, opened the session with fundamentals of computing, embedded systems, and Arduino technology, highlighting diverse boards such as Lilypad, Mega, Nano, and Uno.

He emphasized experiential learning, prototyping, debugging, and optimization as essential skills for engineers. In the second half, Dr.

Manvinder Sharma, Associate Professor, provided demonstrations on Arduino Uno programming, device interfacing, and simulations using Tinkercad. Students gained hands-on experience through mini-projects including a Traffic Light Control System and Gas Detection System, learning sensor interfacing, LED control, and real-time data processing.

The workshop aligned with SDGs 4, 9, 11, and 12, fostering innovation, sustainability, and quality education.', 'WORKSHOP', 'PAST', '2026-02-21', 'Event', 'Chitkara University, Rajpura Campus', 'DICE · Chitkara University', 'Completed', '', false, false, array['Official DICE Chronicle Event', '2026-02-21'], array['Event Completed', '9 Photos']),
    ('past-evt-16', 'Shiksha Mahakumbh Abhiyan 2025', 'Department of Interdisciplinary Courses in Engineering (DICE), played a key role in organising and coordinating at Shiksha Mahakumbh Abhiyan 2025 which was held from 31st October to 2nd November 2025 at the National Institute of Pharmaceutical Education & Research (NIPER), Mohali, Punjab. The event served as a national platform uniting educators, researchers, innovators, and students from across India to deliberate on the evolving landscape of education and its role in building Viksit Bharat @ 2047.

Dr Rajneesh Talwar, Professor & Dean, DICE, Chitkara University, and the team of the department actively contributed to two major events i.e Project display and Paper presentation. the Project Display Event, where innovative projects from schools and colleges across India showcased creativity, technology, and social impact.Dr Talwar chaired the technical session on “EdTech and Digital Education,” where 15 research papers were presented, highlighting transformative ideas in AI-enabled learning, digital pedagogy, and technology-driven education.The contribution of the Department of Interdisciplinary Courses in Engineering (DICE), Chitkara University, in the Shiksha Mahakumbh Abhiyan 2025 underscores the university’s commitment to educational innovation, interdisciplinary collaboration, and national educational development.', 'WORKSHOP', 'PAST', '2025-11-02', 'Event', 'Chitkara University, Rajpura Campus', 'DICE · Chitkara University', 'Completed', '', false, false, array['Official DICE Chronicle Event', '2025-11-02'], array['Event Completed', '6 Photos']),
    ('past-evt-15', 'Exploring Hackathons and Projects with DICE', 'Dr. Rajneesh Talwar led an engaging session titled ''Exploring Hackathons and Projects with DICE'' for first-year students of Computer Science Engineering (CSE), Artificial Intelligence (AI), and Future Technology.

The session emphasized the power of innovation, highlighting how technology and creativity can come together to drive meaningful societal impact. Dr.

Talwar encouraged students to cultivate an innovative mindset early in their academic journey.

Smart India Hackathon (SIH) 2025: Dr. Talwar provided detailed insights into SIH 2025, a national-level platform that enables students to develop innovative solutions to real-world challenges through teamwork.

The hackathon covers various themes, including:

- Smart Automation,Smart Resource Conservation

Smart Education,Disaster Management

Blockchain & Cybersecurity,Renewable / Sustainable Energy

Travel & Tourism,Clean & Green Technology

Robotics and Drones,Transportation & Logistics,Smart Vehicles

Agriculture, FoodTech & Rural Development,MedTech / BioTech / HealthTech

Heritage & Culture,Fitness & Sports

Toys & Games, Space Technology

Dr. Talwar shared tips on analyzing problem statements, aligning solutions with industry and societal needs, and building effective multidisciplinary teams.

The session inspired students to utilize DICE as a hub for innovation and experimentation, preparing them for SIH 2025 and other hackathons, entrepreneurial ventures, and future-ready projects', 'WORKSHOP', 'PAST', '2025-08-29', 'Event', 'Chitkara University, Rajpura Campus', 'DICE · Chitkara University', 'Completed', '', false, false, array['Official DICE Chronicle Event', '2025-08-29'], array['Event Completed', '1 Photos']),
    ('past-evt-13', 'Techinnovate 2.0', 'Department of Interdisciplinary Courses in Engineering (DICE) at Chitkara University organized “TECHINNOVATE 2.0”, a showcase of creativity and innovation in technology. The event featured the top 36 projects selected from over 200+ submissions.

The projects were meticulously curated for their innovation, real world applicability and technical finesse.The event was inaugurated with great enthusiasm by Dr. K.K.

Mishra,(Pro Vice Chancellor Accreditation and Quality Assurance Cell), Dr. Rakesh Sharma (Registrar), and Dr.

Praveen Kumar Khosla (Pro Vice Chancellor, Advanced research). The event also saw the participation of Dr.

Rajeev (Controller of Examinations), and Dr. Shushil Narang, Dean AI .

Dr. Rajneesh Talwar, Professor and Dean, DICE, warmly welcomed the dignitaries and accompanied them as they interacted with the students.Students demonstrated a wide array of IoT-based innovations across diverse domains such as smart healthcare, home automation, liquid vending systems, wearable technologies, human follower rovers and stair-climbing robots.

The event highlighted the ingenuity and technical acumen of young engineers aiming to solve real-world challenges through smart technology.Among the displayed projects, five outstanding innovations were awarded for their excellence in design, implementation and societal impact. TECHINNOVATE 2.0 served not only as a platform to celebrate student innovation but also as a bridge between academic learning and industry relevance.This event fostered an environment of learning, collaboration, and future-focused thinking, encouraging students to build solutions that contribute meaningfully to society and covered SDG 3 – Good Health and Well-being, SDG 4 – Quality Education, SDG 7 – Affordable and Clean Energy, SDG 9 – Industry, Innovation and Infrastructure, SDG 11 – Sustainable Cities and Communities, SDG 12 – Responsible Consumption and Production and SDG 17 – Partnerships for the Goals', 'WORKSHOP', 'PAST', '2025-05-19', 'Event', 'Chitkara University, Rajpura Campus', 'DICE · Chitkara University', 'Completed', '', false, false, array['Official DICE Chronicle Event', '2025-05-19'], array['Event Completed', '10 Photos']),
    ('past-evt-12', 'Technovision 4.0', 'The Department of Interdisciplinary Courses in Engineering (DICE) at Chitkara University proudly hosted TECHNOVISION 4.0 — a vibrant celebration of innovation, creativity, and real-world problem-solving. From an automated voice-controlled wheelchair to a gesture-based navigation system for the visually impaired, the event spotlighted 34 standout projects handpicked from over 180+ submissions — each a testament to the ingenuity of our budding engineers.', 'WORKSHOP', 'PAST', '2025-05-31', 'Event', 'Chitkara University, Rajpura Campus', 'DICE · Chitkara University', 'Completed', '', false, false, array['Official DICE Chronicle Event', '2025-05-31'], array['Event Completed', '12 Photos']),
    ('past-evt-11', 'Expert Session By Dr.Rajneesh Talwar for Abstract writing', 'A pre-conference workshop session was organised by CRIO, Chitkara on “Topic: Think, Test, Theorize: Interactive Bootcamp on Psychological Research Design”on 14th July 2025.An expert session was organized for psychology students wherein Dr. Rajneesh Talwar, Dean DICE deliberated on the topic.

The session aimed to equip students with the essential skills and techniques required to write an effective abstract for international conference. Dr.Talwar began the session by emphasizing the significance of abstracts in academic submissions, particularly in international conferences and journal where the abstract often determines acceptance and sets the stage for presentation impact.

Key points covered included: Understanding the Abstract Structure, Characteristics of a Good Abstract, Common Mistakes to Avoid, Tips for Success. The session also included a practical segment where students were shared a sample abstracts based on hypothetical research topics.

The session was informative and well-received by the participants. Dr.

Rajneesh Talwar’s expertise and engaging delivery greatly enhanced the students’ understanding of abstract writing. The session concluded with an interactive Q&A, allowing students to clarify doubts and gain deeper insight into academic writing standards for international platforms.', 'WORKSHOP', 'PAST', '2025-07-14', 'Event', 'Chitkara University, Rajpura Campus', 'DICE · Chitkara University', 'Completed', '', false, false, array['Official DICE Chronicle Event', '2025-07-14'], array['Event Completed', '3 Photos']),
    ('past-evt-10', 'Vigyaan Manthan 2025', 'Department of Interdisciplinary courses in engineering (DICE) showcased 30 Projects in "Vigyaan Manthan 2025" held at Chitkara University, Punjab in alpha zone on 24-04-2025. This inspiring event was supported by the Punjab State Council for Science and Technology, highlighting a strong commitment to fostering innovation and scientific spirit among young minds.

Students from DICE showcased an impressive array of innovative projects focused on Electric Vehicles, Internet of Things (IoT), sustainable energy solutions, and smart automation demonstrating the future-ready mindset and technical prowess of Chitkara’s budding engineers.', 'WORKSHOP', 'PAST', '2025-04-24', 'Event', 'Chitkara University, Rajpura Campus', 'DICE · Chitkara University', 'Completed', '', false, false, array['Official DICE Chronicle Event', '2025-04-24'], array['Event Completed', '1 Photos']),
    ('past-evt-9', 'Indo-African Academia Industry Meet', 'Department of Interdisciplinary Courses in Engineering (DICE Chitkara University) presented their innovative project, “Smart Electric Wheelchair,” at the Indo-African Academia Industry Meet on hashtag#Healthcare hashtag#Innovations, held on April 7, 2025. The event was jointly organized by the Department of Healthcare Management, Chitkara Business School, and the DST-funded Chitkara University Technology Enabling Centre (CU-TEC).

This project was mentored by Dr. Rajneesh Talwar, Professor and Dean, DICE.

Foreign delegates from Africa attended the event and commended the innovation, calling it “a very good and impactful initiative that aligns well with current global healthcare needs.” The project bridges the gap between engineering and healthcare, embodying a true interdisciplinary approach to solving real-world problems.', 'WORKSHOP', 'PAST', '2025-04-07', 'Event', 'Chitkara University, Rajpura Campus', 'DICE · Chitkara University', 'Completed', '', false, false, array['Official DICE Chronicle Event', '2025-04-07'], array['Event Completed', '1 Photos']),
    ('past-evt-8', 'Arduino/NodeMCU using Sensors', 'The Department of Interdisciplinary Courses in Engineering (DICE) at Chitkara University organized a hands-on workshop titled - “Arduino/NodeMCU Using Sensors” on April 4, 2025, at Turing Block (TG022). The session was led by Prof.

(Dr.) Rajneesh Talwar, Dean, DICE, and Dr. Pardeep Kumar Jindal, DICE department.

Dr. Talwar introduced participants to the capabilities of Arduino and NodeMCU platforms in IoT applications, emphasizing their use with various sensors.', 'WORKSHOP', 'PAST', '2025-04-14', 'Event', 'Chitkara University, Rajpura Campus', 'DICE · Chitkara University', 'Completed', '', false, false, array['Official DICE Chronicle Event', '2025-04-14'], array['Event Completed', '1 Photos']),
    ('past-evt-7', 'Innovative Ideas Implementation Using Drone', 'The Department of Interdisciplinary Courses in Engineering (DICE) at Chitkara University organized a workshop titled "Innovative Ideas Implementation Using Drone" on February 13, 2025. The session, focused on leveraging drone technology for innovation and real-world applications.', 'WORKSHOP', 'PAST', '2025-02-13', 'Event', 'Chitkara University, Rajpura Campus', 'DICE · Chitkara University', 'Completed', '', false, false, array['Official DICE Chronicle Event', '2025-02-13'], array['Event Completed', '1 Photos']),
    ('past-evt-6', 'Innovation in Computer Vision Techniques', 'Chitkara University''s DICE department hosted a hands-on workshop on "Innovation in Computer Vision Techniques" to bridge academia and industry. Dr.

Rajneesh Talwar emphasized computer vision’s significance in various industries. Industry expert Mr.

Sarabjit Singh introduced key concepts like image processing and object detection. His team led practical sessions.', 'WORKSHOP', 'PAST', '2025-02-27', 'Event', 'Chitkara University, Rajpura Campus', 'DICE · Chitkara University', 'Completed', '', false, false, array['Official DICE Chronicle Event', '2025-02-27'], array['Event Completed', '1 Photos']),
    ('past-evt-5', 'National Science Day Presentation Competition', 'DICE organized a presentation competition on indigenous technologies, promoting innovation and scientific curiosity among students. 66 presentations showcased creative ideas, enhancing research skills and communication abilities.', 'WORKSHOP', 'PAST', '2024-02-28', 'Event', 'Chitkara University, Rajpura Campus', 'DICE · Chitkara University', 'Completed', '', false, false, array['Official DICE Chronicle Event', '2024-02-28'], array['Event Completed', '1 Photos']),
    ('past-evt-4', 'Arduino and IoT Workshop', 'DICE organized a workshop focusing on Arduino and IoT, led by Dr. Rajneesh Talwar and Dr.

Manvinder Sharma. Students gained hands-on experience in coding, implementing LED circuits, traffic lights, and more, fostering innovation in engineering.', 'WORKSHOP', 'PAST', '2024-02-03', 'Event', 'Chitkara University, Rajpura Campus', 'DICE · Chitkara University', 'Completed', '', false, false, array['Official DICE Chronicle Event', '2024-02-03'], array['Event Completed', '1 Photos']),
    ('past-evt-3', 'Dice-Skoar Gamers Arcade', 'Organized the ''DICE-SKOAR Gamers Arcade''. Over 500 students participated, experiencing AR/VR gaming, PS5, and laptop gaming.

The event showcased how gaming technologies enhance learning and offered online gaming competitions with cash prizes.', 'WORKSHOP', 'PAST', '2023-12-08', 'Event', 'Chitkara University, Rajpura Campus', 'DICE · Chitkara University', 'Completed', '', false, false, array['Official DICE Chronicle Event', '2023-12-08'], array['Event Completed', '1 Photos']),
    ('past-evt-2', 'Expert Talk on Data Structures', 'DICE organized an Expert Talk on Data Structures at Plato Hall. Dr.

Rajneesh Talwar introduced the session, followed by Dr. Sandeep Sachdeva''s informative talk covering types, applications, time complexity, optimization, and live coding demonstrations.', 'WORKSHOP', 'PAST', '2023-08-04', 'Event', 'Chitkara University, Rajpura Campus', 'DICE · Chitkara University', 'Completed', '', false, false, array['Official DICE Chronicle Event', '2023-08-04'], array['Event Completed', '1 Photos']),
    ('past-evt-1', 'International Conference', 'Dr. Rajneesh Talwar''s project paper on ''E-Bike'' was selected at the International Conference, organized by DST-Centre, Panjab University, RFRF, FPTU-Vietnam, NTU-UK, and CICU.

The conference facilitated discussions on practical knowledge opportunities, and funding initiatives, aiming to foster innovation and collaboration between industry, and government bodies.', 'WORKSHOP', 'PAST', '2023-01-01', 'Event', 'Chitkara University, Rajpura Campus', 'DICE · Chitkara University', 'Completed', '', false, false, array['Official DICE Chronicle Event', '2023-01-01'], array['Event Completed', '1 Photos']),
    ('past-evt-14', 'Exploring Hackathons and Projects with DICE', 'Poster highlight from the DICE event series.', 'WORKSHOP', 'PAST', '2025-08-30', 'Event', 'Chitkara University, Rajpura Campus', 'DICE · Chitkara University', 'Completed', '', false, false, array['Official DICE Chronicle Event', '2025-08-30'], array['Event Completed', '1 Photos']),
    ('past-hack-1', 'Smart India Hackathon', 'The Department of Interdisciplinary Courses in Engineering (DICE), Chitkara University, successfully organised the Internal Smart India Hackathon (SIH) 2026 on 12 September 2026, creating an exciting platform for young innovators to transform ideas into impactful solutions. Aligned with the SIH 2026 themes, the event brought together enthusiastic student teams to tackle real-world challenges through technology, creativity, interdisciplinary collaboration, and entrepreneurial thinking.1206 Students from different departments of the university registered for the event.

From ideation to solution development, students demonstrated remarkable enthusiasm, technical skills, teamwork, and a strong commitment to building solutions that can create meaningful societal, environmental, and economic impact.The event was further enriched by the presence of distinguished speakers Dr. Naveen Babu, Pro Chancellor Academics; Dr.

Nitya Parkash, CEO, Quality New Zealand Education; and Dr. Rajneesh Talwar, Professor and Dean, DICE.

Their inspiring insights on innovation, emerging technologies, interdisciplinary education, global competencies, and hackathon-driven problem-solving motivated students to think boldly and turn challenges into opportunities. The Internal SIH 2026 reflects DICE’s commitment to nurturing future-ready innovators, entrepreneurs, and problem-solvers who can contribute to India’s journey towards a technology-driven and innovation-led future', 'HACKATHON', 'PAST', '2026', 'Hackathon', 'Chitkara University, Rajpura Campus', 'DICE · Innovation Cell', 'Completed', '', false, false, array['DICE Hackathon Chronicle', '2026'], array['Hackathon Completed', '2026']),
    ('past-hack-2', 'Smart India Hackathon', 'The Department of Interdisciplinary Courses in Engineering (DICE) in Association with Institute Innovation council, organized an Internal Hackathon from 23rd to 25th September 2025 to identify and select the best teams for upcoming SMART INDIA HACKATHON. The event witnessed an overwhelming participation of around 1800 Students, showcasing their innovative ideas in both software and hardware categories.

Students from diverse disciplines including CSE (Core), CSE (AI), CSE (AIML), ECE, Electrical, BBA, and BCA, Design Department actively participated, reflecting the true spirit of interdisciplinary collaboration.Projects were evaluated by a panel of expert judges, who assessed the teams on parameters such as innovation, technical feasibility, problem-solving approach, and implementation potential. The Hackathon served as a platform for students to demonstrate creativity, teamwork, and practical application of knowledge, while fostering a culture of innovation and entrepreneurship at the university.', 'HACKATHON', 'PAST', '2025', 'Hackathon', 'Chitkara University, Rajpura Campus', 'DICE · Innovation Cell', 'Completed', '', false, false, array['DICE Hackathon Chronicle', '2025'], array['Hackathon Completed', '2025']),
    ('past-hack-3', 'Smart Cataloging Hackathon with Shopclues', 'The Smart Cataloguing Hackathon, a collaboration between Dice Explore Lab and Shopclues, illuminated the critical role of cataloguing in today’s digital world. Guided by industry mentors and Dr.

Rajneesh Talwar, students dove into website development with enthusiasm and purpose.

Over two days, the event buzzed with creativity and teamwork as participants refined their projects with expert feedback. The atmosphere was a mix of serious innovation and joyful camaraderie — games like ''Chinese Whisper'' and a jamming session added lighthearted breaks.

On the final day, anticipation peaked during a crucial mentoring round. Selected teams presented their solutions, impressing judges with their skill and originality.

In the end, the top team was crowned, their success reflecting the event’s core spirit: collaboration, ingenuity, and resilience. The hackathon left behind a legacy of inspiration, motivating students to continue pushing boundaries in the evolving field of digital cataloguing.', 'HACKATHON', 'PAST', '2024', 'Hackathon', 'Chitkara University, Rajpura Campus', 'DICE · Innovation Cell', 'Completed', '', false, false, array['DICE Hackathon Chronicle', '2024'], array['Hackathon Completed', '2024']),
    ('past-hack-4', 'Sap Hackathon', 'Chitkara University, (DICE) hosted the regional round of SAP national level Hackfest''24 on April 23, 2024. The event brought together students from various colleges and streams creating a vibrant atmosphere of innovation and collaboration with a focus on problem-solving and creativity,The hackfest''24 featured 3 themes : Crowd source disaster management , Green credit management , Empowering the future: Hacking solution for renewable energy.

There were 97 teams i.e around 380 students who participated in the event.

Event was inaugurated at Exploratorium where panel was welcomed by a big round of applause

Dr. Rajneesh Talwar Dean DICE welcomed all the audience and judges.

Mr. Rahul Sachdev director and head SAP university alliances program - India subcontinent SAP motivated students to participate in all such events and informed them about the selection procedure and final round to be held in july.

Dr. Kuldeep Sharma made students familiar with the importance of hackathon and how the same will help them in placements.

Six panels with each having one industry expert and one Academic expert were formed to look into the ideas being presented by the teams. Each team got 10 minutes for pitch and 5 minutes for question answers.

The Chitkara University College Hackfest''24 in association with SAP served as a catalyst for creativity, collaboration, and problem-solving among students. It provided a platform for participants to apply their skills to real-world challenges, fostering innovation and entrepreneurship.

The event also strengthened industry-academia partnerships and highlighted the importance of technology in addressing societal issues. The event not only encouraged innovation but also inspired participants to continue exploring new ideas and pushing the boundaries of technology.', 'HACKATHON', 'PAST', '2024', 'Hackathon', 'Chitkara University, Rajpura Campus', 'DICE · Innovation Cell', 'Completed', '', false, false, array['DICE Hackathon Chronicle', '2024'], array['Hackathon Completed', '2024']),
    ('past-hack-5', 'Hackathon on Solution For Waste Reduction In Association With Punjab Pollution Control Board', 'The Hackathon on “Solutions for Waste Reduction,” organized by DICE in association with PPCB, engaged students for two days of innovation and learning. Participants developed impactful projects addressing waste management and were evaluated on pitching, presentation, innovation, and feasibility by a distinguished panel including Mr.

Rajeev Goyal, Er. Rohit Singla from PPCB, and Dr.

Rajneesh Talwar, Dean, DICE. Dr.

Madhu Chitkara, Pro Chancellor of Chitkara University, graced the occasion, inspiring everyone with her guidance. In the hardware category, Team Shubham and Anjani from Sant Longowal Institute of Engineering and Technology won first prize for their solution to prevent water contamination, while Team Vizion from Dronacharya College of Engineering and Team Falcons from Baba Banda Singh Bahadur Engineering College secured second and third prizes respectively.

In the software category, Team Vikas Kumar Garg from Baba Farid College, Bathinda, earned first prize for their method to degrade PET plastic, followed by Team OBOT with their tree-planting initiative and Team DigiAccess with a solution for reducing food and paper waste. Dr.

Madhu Chitkara presented awards to the winners, and all participants were felicitated with certificates and gifts. The hackathon inspired the next generation to create sustainable solutions and fostered a spirit of collaboration and technological innovation among everyone involved.', 'HACKATHON', 'PAST', '2023', 'Hackathon', 'Chitkara University, Rajpura Campus', 'DICE · Innovation Cell', 'Completed', '', false, false, array['DICE Hackathon Chronicle', '2023'], array['Hackathon Completed', '2023']),
    ('past-comp-19', 'Chitkara University (DICE Team) participates at IIT Mandi in Xpecto 2026: 14-16March 2026', 'A team of fifteen students from Chitkara University participated in Xpecto 2026, the annual technical fest of IIT Mandi. Students actively participated in various events that challenged their problem-solving abilities and teamwork.

Apart from competitions, the fest offered valuable learning opportunities through workshops and interactions with students from different institutions. These exchanges broadened students perspectives and encouraged them to explore new ideas and technologies.What made this journey truly memorable was the strong sense of teamwork among the group.From preparing for events to supporting each other throughout the fest, students grew together as a team.

The team participated in the WedTech Hackathon, where innovative ideas were developed and practical skills were applied to solve real-world problems. It was a great learning experience that enhanced teamwork, creativity, and technical knowledge.The team attended the Messier Marathon.

It was a completely new and exciting experience, and a lot was learned from it. The team also attended an AI/ML workshop at IIT Mandi, where valuable knowledge about artificial intelligence and machine learning was gained.Surrounded by the scenic beauty of Himachal Pradesh, the campus of IIT Mandi provided an inspiring setting for learning and innovation.

Students participation in Xpecto 2026 was not just about competing—it was about gaining experience, building connections, and returning with new confidence and insights.', 'HACKATHON', 'PAST', '2026-03-13 to 2026-03-15', 'Competition', 'IIT Mandi', 'IIT Mandi', 'Completed', '', false, false, array['A team of fifteen students from Chitkara University participated in Xpecto 2026, the annual technical fest of IIT Mandi. Students actively participated in various events that challenged their problem-solving abilities and teamwork. Apart from competitions, the fest offered valuable learning opportunities through workshops and interactions with students from different institutions. These exchanges broadened students perspectives and encouraged them to explore new ideas and technologies.What made this journey truly memorable was the strong sense of teamwork among the group.From preparing for events to supporting each other throughout the fest, students grew together as a team. The team participated in the WedTech Hackathon, where innovative ideas were developed and practical skills were applied to solve real-world problems. It was a great learning experience that enhanced teamwork, creativity, and technical knowledge.The team attended the Messier Marathon. It was a completely new and exciting experience, and a lot was learned from it. The team also attended an AI/ML workshop at IIT Mandi, where valuable knowledge about artificial intelligence and machine learning was gained.Surrounded by the scenic beauty of Himachal Pradesh, the campus of IIT Mandi provided an inspiring setting for learning and innovation. Students participation in Xpecto 2026 was not just about competing—it was about gaining experience, building connections, and returning with new confidence and insights.', 'Organized by: IIT Mandi'], array['Participated', 'Competition']),
    ('past-comp-18', 'Chitkara DICE Team participates at IIT Roorkee annual Techfest, Cognizance', 'DICE Team participated in ‘Bit by Bit’ hackathon, at IIT Roorke,which was supposed to be full stack hackathon, but In every stage of hackathon, students had to build AI agents! Then through some vibe coding and several YouTube tutorials students were finally reached near building one through OpenClaw but then came an issue “Your API limits have reached.

Please buy credits.” This error kept popping up even when students created a new key every time. After a couple hrs of debugging, students still had no luck.

With just 4 hrs left before the final deadline, students switched to n8n and proceeded further. Eventually it turned out to be the easiest way to build AI agents.

In the last 30 mins students had part 1 of project ready- it was supposed to comprehend the input by user and give a humanistic conversational toned output. Students were supposed to build an AI agent that could clean and segregate medical data, and were given 2 CSV files as dataset.

Students submitted text comprehending part of project. Students also attended a guest lecture delivered by CEO of HiLabs, peeked into what was going on in other events, listened to the pitches of students at Techzibition, a professor was narrating his experience and some stories of ISRO, Everything, be it food or other daily necessity items, were very affordable and easily accessible.

Students spent 3 days at IIT Roorkee and as per them, those were the most worth-it 72 hrs. Students are thankful for such an opportunity.

Since it is one of the oldest engineering institutions, it carried a strong sense of tradition and the legacy of Indian culture, while also embodying a perfect blend of cultural heritage and modern innovation. Such participation helps students to learn , grow and innovate.', 'HACKATHON', 'PAST', '2026-03-13 to 2026-03-15', 'Competition', 'IIT Roorkee', 'IIT Roorkee', 'Completed', '', false, false, array['DICE Team participated in ‘Bit by Bit’ hackathon, at IIT Roorke,which was supposed to be full stack hackathon, but In every stage of hackathon, students had to build AI agents! Then through some vibe coding and several YouTube tutorials students were finally reached near building one through OpenClaw but then came an issue “Your API limits have reached. Please buy credits.” This error kept popping up even when students created a new key every time. After a couple hrs of debugging, students still had no luck. With just 4 hrs left before the final deadline, students switched to n8n and proceeded further. Eventually it turned out to be the easiest way to build AI agents. In the last 30 mins students had part 1 of project ready- it was supposed to comprehend the input by user and give a humanistic conversational toned output. Students were supposed to build an AI agent that could clean and segregate medical data, and were given 2 CSV files as dataset. Students submitted text comprehending part of project. Students also attended a guest lecture delivered by CEO of HiLabs, peeked into what was going on in other events, listened to the pitches of students at Techzibition, a professor was narrating his experience and some stories of ISRO, Everything, be it food or other daily necessity items, were very affordable and easily accessible. Students spent 3 days at IIT Roorkee and as per them, those were the most worth-it 72 hrs. Students are thankful for such an opportunity. Since it is one of the oldest engineering institutions, it carried a strong sense of tradition and the legacy of Indian culture, while also embodying a perfect blend of cultural heritage and modern innovation. Such participation helps students to learn , grow and innovate.', 'Organized by: IIT Roorkee'], array['Participated', 'Competition']),
    ('past-comp-17', 'Chitkara (DICE) Shines at IIT Jodhpur', 'On 17 January 2026, IIT Jodhpur hosted a dynamic Hackathon and Startup Presentation Event, showcasing cutting-edge entrepreneurial ideas. The Chitkara (DICE) first year team achieved third position with a visionary startup in the EdTech sector, emphasizing AI-driven adaptive learning systems and cloud-based scalability.

Their solution integrates machine learning analytics to personalize learning, identify gaps, and deliver real-time feedback. By embedding gamification and interactive simulations, the model enhances learner engagement and outcomes.

This recognition highlights the team’s commitment to reimagining education through technology-enabled ecosystems, bridging innovation with academic excellence.', 'HACKATHON', 'PAST', '2026-01-17', 'Competition', 'IIT Jodhpur', 'IIT Jodhpur', 'Completed', '', false, false, array['3rd Position', 'Organized by: IIT Jodhpur'], array['3rd Position', 'Competition']),
    ('past-comp-16', 'DICE team wins First position in Plinth 2025, a SUST-AIN-A-THON held at LMNIIT Jaipur', 'DICE team wins First position in Plinth 2025, a SUST-AIN-A-THON held at LMNIIT JaipurDICE team, under the guidance of Dr. Rajneesh Talwar, Dean DICE, participated with enthusiasm and determination in plinth 2025, a Sustain-a-thon, at LMNIIT , Jaipur held from 24-26th Jan 2025.

Over the three-day event, team worked rigorously on project, which was designed to tackle key environmental challenges. The event required participants to come up with sustainable solutions, ranging from renewable energy solutions to waste management strategies.

After three days of hard work, brainstorming, and collaboration, our team emerged victorious and won the First Prize in the event. The recognition was an acknowledgment of our innovative solution, which we believe can make a real impact in the field of sustainability.

As the first-place winners, our team comprising of Mr Nimarpreet and Parul, 2nd Year Students were awarded a cash prize of ₹10,000 as a token of appreciation for efforts and contributions', 'HACKATHON', 'PAST', '2025-01-24 to 2025-01-26', 'Competition', 'LMNIIT Jaipur', 'LMNIIT Jaipur', 'Completed', '', false, false, array['1st Position', 'Organized by: LMNIIT Jaipur'], array['1st Position', 'Competition']),
    ('past-comp-15', 'DICE wins positions in Sustainable Eco Harvesting - Agro Expo Competition for Green Future', 'Students from the Department of Interdisciplinary Courses in Engineering (DICE) at Chitkara University actively participated in the ''Sustainable Eco Harvesting - Agro Expo for Green Future''held at Alpha Zone on April 2, 2025. Under the mentorship of Dr.

Rajneesh Talwar, Professor and Dean of DICE, students showcased their innovative Electric Vehicle (EV) projects, including the E-Bike, Solar E-Tricycle, Electric Kick Scooter, Electric Cycle, and Bluetooth-Controlled Electric Wheelchair, along with the IoT Project - Mine Guard: Mining Safety. These projects exhibited practical applications of engineering knowledge for sustainable and eco-friendly development.

These innovations aim to reduce carbon footprints by promoting green transportation solutions. Each project was designed with sustainability in mind, integrating renewable energy sources and energy-efficient technologies.

The evaluators, guests and dignitaries not only appreciated the students'' efforts but also took rides on the EV projects. The evaluators and guests congratulated Chitkara University, its students, and their mentor for their innovation and dedication toward sustainable solutions.

With this,student demonstrated their ability to translate theoretical concepts into real-world applications. Through interactions with guests and evaluators, students improved their ability to present and explain their projects effectively', 'HACKATHON', 'PAST', '2025-04-02', 'Competition', 'Chitkara University', 'CURIN', 'Completed', '', false, false, array['2nd, 3rd Position', 'Organized by: CURIN'], array['2nd Position', 'Competition']),
    ('past-comp-14', 'DICE Team at IIT Mandi', 'From Drones to Debugging: Chitkara Students Make a Mark at IIT Mandi Students from Chitkara University’s Department of Interdisciplinary Courses in Engineering (DICE) guided by Dr.Rajneesh Talwar, showcased their talent at XPECTO 2025—the annual tech fest at IIT Mandi, held from March 28–31. Competing alongside top institutions like IIT Mandi, DTU, PEC, IIT Delhi, and more, our students participated in high-impact events such as Domination, Wall Maze Solver, Sky Quest R-1 & R-2, Samsaya, Dementia, and Frost Hack.', 'HACKATHON', 'PAST', '2025-03-31', 'Competition', 'IIT Mandi', 'IIT Mandi', 'Completed', '', false, false, array['From Drones to Debugging: Chitkara Students Make a Mark at IIT Mandi Students from Chitkara University’s Department of Interdisciplinary Courses in Engineering (DICE) guided by Dr.Rajneesh Talwar, showcased their talent at XPECTO 2025—the annual tech fest at IIT Mandi, held from March 28–31. Competing alongside top institutions like IIT Mandi, DTU, PEC, IIT Delhi, and more, our students participated in high-impact events such as Domination, Wall Maze Solver, Sky Quest R-1 & R-2, Samsaya, Dementia, and Frost Hack.', 'Organized by: IIT Mandi'], array['Participated', 'Competition']),
    ('past-comp-13', 'TechQuake 2023', '1st, 2nd, 3rd Position', 'HACKATHON', 'PAST', '2023-10-18', 'Competition', 'S.B.S. State University', 'Indian Society for Technical Education', 'Completed', '', false, false, array['1st, 2nd, 3rd Position', 'Organized by: Indian Society for Technical Education'], array['1st Position', 'Competition']),
    ('past-comp-12', 'Engineer''s Day Celebrations', '2nd Position', 'HACKATHON', 'PAST', '2023-09-15', 'Competition', 'Rajpura', 'Chitkara University, Punjab', 'Completed', '', false, false, array['2nd Position', 'Organized by: Chitkara University, Punjab'], array['2nd Position', 'Competition']),
    ('past-comp-11', 'Hackathon Solution for Waste Reduction', '3rd Position', 'HACKATHON', 'PAST', '2023-06-30', 'Competition', 'Rajpura', 'Chitkara University, Punjab', 'Completed', '', false, false, array['3rd Position', 'Organized by: Chitkara University, Punjab'], array['3rd Position', 'Competition']),
    ('past-comp-10', 'Hack IT Sapiens', '1st and 2nd Position', 'HACKATHON', 'PAST', '2023-04-14', 'Competition', 'Jaipur', 'Poornima College of Engineering', 'Completed', '', false, false, array['1st and 2nd Position', 'Organized by: Poornima College of Engineering'], array['1st Position', 'Competition']),
    ('past-comp-9', 'Energy Conservation Week', 'Students from the Department of Interdisciplinary Courses in Engineering (DICE), Chitkara University, participated in the ''Energy Conservation Week'' competition held at IIT Ropar on 29th March 2023. It was a valuable learning experience, as the students not only presented their innovative ideas but also explored several projects on energy conservation presented by students from various universities, including IIT Ropar, Chandigarh University, and Guru Nanak Dev University.

The DICE students presented their project titled ''ECP 2-Wheeler'', which focused on energy saving by converting old, existing two-wheelers into electric vehicles. This initiative highlighted a sustainable approach to mobility and energy conservation.', 'HACKATHON', 'PAST', '2023-03-29', 'Competition', 'Ropar', 'Indian Institute of Technology', 'Completed', '', false, false, array['3rd Position', 'Organized by: Indian Institute of Technology'], array['3rd Position', 'Competition']),
    ('past-comp-8', 'Chitkara Valorant Championship', '2nd Position', 'HACKATHON', 'PAST', '2023-02-19', 'Competition', 'Rajpura', 'Chitkara University, Punjab', 'Completed', '', false, false, array['2nd Position', 'Organized by: Chitkara University, Punjab'], array['2nd Position', 'Competition']),
    ('past-comp-7', '5th Technovation Hackathon', '3rd Position', 'HACKATHON', 'PAST', '2023-01-30', 'Competition', 'Greater Noida', 'Sharda University', 'Completed', '', false, false, array['3rd Position', 'Organized by: Sharda University'], array['3rd Position', 'Competition']),
    ('past-comp-6', 'India International Science Festival', '3rd Position', 'HACKATHON', 'PAST', '2023-01-21', 'Competition', 'Bhopal', 'Ministry of Science & Technology, Department of Atomic Energy, Government of M.P. India', 'Completed', '', false, false, array['3rd Position', 'Organized by: Ministry of Science & Technology, Department of Atomic Energy, Government of M.P. India'], array['3rd Position', 'Competition']),
    ('past-comp-5', 'Smart App Development Hackathon', '3rd Position', 'HACKATHON', 'PAST', '2023-01-20', 'Competition', 'Punjab', 'Department of Computer Engineering and Science', 'Completed', '', false, false, array['3rd Position', 'Organized by: Department of Computer Engineering and Science'], array['3rd Position', 'Competition']),
    ('past-comp-4', 'Tech. Hacks 3.0', '3rd Position', 'HACKATHON', 'PAST', '2023-01-07', 'Competition', 'Punjab', 'Department of Electronics and Communication Engineering', 'Completed', '', false, false, array['3rd Position', 'Organized by: Department of Electronics and Communication Engineering'], array['3rd Position', 'Competition']),
    ('past-comp-3', 'Swach Technology Challenge', '3rd Position', 'HACKATHON', 'PAST', '2022-12-12', 'Competition', 'Chandigarh', 'Ministry of Housing & Urban Affairs', 'Completed', '', false, false, array['3rd Position', 'Organized by: Ministry of Housing & Urban Affairs'], array['3rd Position', 'Competition']),
    ('past-comp-2', 'Tech. Future Hackathon', '3rd Position', 'HACKATHON', 'PAST', '2022-11-28', 'Competition', 'FITT-IIT Delhi', 'Foundation for Innovation and Technology Transfer FITI', 'Completed', '', false, false, array['3rd Position', 'Organized by: Foundation for Innovation and Technology Transfer FITI'], array['3rd Position', 'Competition']),
    ('past-comp-1', 'CentuRlTon Hackathon', '3rd Position', 'HACKATHON', 'PAST', '2022-11-25', 'Competition', 'Bengaluru', 'Ramaiyah Institute of Technology', 'Completed', '', false, false, array['3rd Position', 'Organized by: Ramaiyah Institute of Technology'], array['3rd Position', 'Competition']),
    ('past-visit-1', 'REV Expo 2025', 'The Department of Interdisciplinary Courses in Engineering (DICE) at Chitkara University, Punjab, organized an educational visit for students from various engineering disciplines on March 8, 2025, to the Renewable Energy and Electric Vehicle (REV) Expo 2025 in Chandigarh. Dr.

Rajneesh Talwar, Professor and Dean of DICE, along with faculty members, led a group of 60+ students to gain practical exposure to emerging technologies in sustainable energy and electric mobility. During the visit, students explored the latest advancements in electric vehicles, solar panels, IoT-based solar management systems, batteries and battery management system solutions.', 'SEMINAR', 'PAST', '2025-03-08', 'Industrial Visit', 'REV Expo 2025', 'DICE · Industry Connect', 'Completed', '', false, false, array['Industrial Visit', '2025-03-08'], array['Industry Exposure', 'Completed']),
    ('past-visit-2', 'MachAuto Expo Visit', 'Department of Interdisciplinary Courses in Engineering (DICE) organized an educational trip to Machautoexpo 2025 at Ludhiana on 22-02-2025. The visit aimed at exposing students to the latest advancements in engineering, manufacturing, and automation technologies.

Dr. Rajneesh Talwar, Professor and Dean of DICE, along with students from various engineering branches, participated in the visit, making it an enriching learning experience.

Machautoexpo 2025 showcased a wide range of emerging technologies, including Robotics, Automation, Industrial IoT (IIoT), Advance Manufacturing Technologies and 3D printing.', 'SEMINAR', 'PAST', '2025-02-22', 'Industrial Visit', 'MachAuto Expo Visit', 'DICE · Industry Connect', 'Completed', '', false, false, array['Industrial Visit', '2025-02-22'], array['Industry Exposure', 'Completed']),
    ('past-visit-3', 'Chitkara University Secures Prestigious Funding for AI-Smart Farming Project', 'The Department of Interdisciplinary Courses in Engineering (DICE), Chitkara University, has achieved a significant milestone with its project, "AI-Smart Farming using IoT and GIS," receiving esteemed funding from Indian Institute of Technology, Ropar. Among numerous submissions from across India, the project was recognised as one of the top four.

The distinguished honour was conferred at IIT Ropar upon Dr. Rajneesh Talwar, Dean, and Dr.

Manvinder Sharma, Associate Professor, DICE, in the presence of Dr. Madhu Chitkara, Pro-Chancellor, Chitkara University.

The award was presented by Keshav Hingonia, IAS, Punjab, and Dr. Jatinder Kaur Arora, Former Executive Director, PSCST.', 'SEMINAR', 'PAST', '2024-01-01', 'Industrial Visit', 'Chitkara University Secures Prestigious Funding for AI-Smart Farming Project', 'DICE · Industry Connect', 'Completed', '', false, false, array['Industrial Visit', '2024-01-01'], array['Industry Exposure', 'Completed']),
    ('past-visit-4', 'Chitkara University Represents Punjab at Bharatiya Vigyan Sammelan 2023', 'From December 21 to 24, 2023, the 6th Bharatiya Vigyan Sammelan and Expo, jointly organized by Vijnana Bharati and the Government of Gujarat, took place in Ahmedabad. Dr.

Rajneesh Talwar, Dean of the Department of Interdisciplinary Courses in Engineering (DICE) at Chitkara University, was invited as a judge and represented both the university and the state of Punjab as the ''State Coordinator''. At the event, Dr.

Talwar shared his valuable insights with participants, thought leaders, and organizers. The Bharatiya Vigyan Sammelan showcased a diverse range of activities, including a themed conference, a science exhibition, and interactive sessions with scientists from India and abroad.

BVS 2023 aimed to provide an excellent platform for integrating and showcasing Indian traditional practices, grassroots innovations, and contributions of common people in science, alongside the scientific contributions of researchers and scientists in contemporary science. The event welcomed scientists, researchers, academicians, technocrats, grassroots innovators, farmers, artisans, and students to share their research, scientific innovations, and creative ideas aimed at providing sustainable solutions for the country''s problems.

Dr. Talwar''s participation underscored Chitkara University''s commitment to promoting scientific advancements and fostering collaboration in the field of science and technology.', 'SEMINAR', 'PAST', '2023-12-21', 'Industrial Visit', 'Chitkara University Represents Punjab at Bharatiya Vigyan Sammelan 2023', 'DICE · Industry Connect', 'Completed', '', false, false, array['Industrial Visit', '2023-12-21'], array['Industry Exposure', 'Completed']),
    ('past-visit-5', 'Innovative Endeavors: DICE Technovation Project Exhibition at Chitkara University', 'On December 13, 2023, DICE at Chitkara University, Punjab, organized a Project Exhibition titled DICE Technovation: A Step Towards Innovations at Alpha Zone, Chitkara University. The event, graced by Mr.

Jogvinder Singh, M.D., and Mr. Gagan from Solitarie Infosystems Pvt.

Ltd., showcased 60 projects from first-year students, attracting over 500 participants. Projects featured advanced technologies such as IoT, Li-Fi, and Machine Learning, reflecting the students'' dedication to innovation.

Participants presented their ideas, designs, and prototypes, fostering collaboration and knowledge exchange within the engineering community. Under the leadership of Dr.

Rajneesh Talwar, the Project Exhibition celebrated innovation and provided invaluable exposure to real-world engineering challenges. The event''s success underscored the talent, creativity, and collaborative spirit of the engineering community at Chitkara University.', 'SEMINAR', 'PAST', '2023-12-13', 'Industrial Visit', 'Innovative Endeavors: DICE Technovation Project Exhibition at Chitkara University', 'DICE · Industry Connect', 'Completed', '', false, false, array['Industrial Visit', '2023-12-13'], array['Industry Exposure', 'Completed']),
    ('past-visit-6', 'Blockbash Workshop: Unlocking the Power of Blockchain at Chitkara University', 'In collaboration with the 3rd Year Computer Science Engineering (CSE) department, the Department of Interdisciplinary Courses in Engineering (DICE) at Chitkara University organized a two-day workshop titled Blockbash Workshop on November 23 and 24, 2023. The workshop, inaugurated by Dr.

Rajneesh Talwar, Dean of DICE, and Dr. Rupali Gill, Dean of 3rd Year CSE, aimed to equip students with the fundamentals of blockchain technology.

Led by Vinayak Kalra from Crewsphere ICP India Hub, the workshop provided a comprehensive introduction to blockchain technology, emphasizing its decentralized and distributed nature. Students were guided through the Motoko playground on GitHub, learning to create smart contracts and decentralized applications step by step.

Upon completion of the workshop, students received certification from Crewsphere ICP India Hub, accrediting them as Level-1 Blockchain Developers. Mentors continued to support students in their blockchain projects through online interactions on platforms like Google Meet.

Additionally, each participant received coupons worth Rs 1000/- to aid in their projects, with winning teams standing a chance to win up to Rs 25,000/- upon project submission. The Blockbash Workshop not only empowered students with blockchain development skills but also provided them with the resources and support needed to pursue their blockchain projects effectively.', 'SEMINAR', 'PAST', '2023-11-23', 'Industrial Visit', 'Blockbash Workshop: Unlocking the Power of Blockchain at Chitkara University', 'DICE · Industry Connect', 'Completed', '', false, false, array['Industrial Visit', '2023-11-23'], array['Industry Exposure', 'Completed']),
    ('past-visit-7', 'Empowering Minds: Exploring Machine Learning Workshop at Chitkara University', 'On November 16, 2023, the Department of Interdisciplinary Courses in Engineering (DICE) at Chitkara University organized a workshop titled Exploring Machine Learning. Led by Dr.

Satyajit Anand, an expert in the field, the workshop aimed to provide attendees with a comprehensive understanding of machine learning and its practical applications. Prof (Dr.) Rajneesh Talwar, Dean of DICE, commenced the event with an insightful introduction highlighting the significance of machine learning in today''s technological landscape.

Dr. Anand''s presentation covered core machine learning concepts, types, and real-world applications across various industries.

Attendees were guided through practical implementation, including dataset handling, data visualization, and model building. The workshop fostered open dialogue, encouraging participants to explore further in the field of machine learning.

It was a significant step in nurturing a culture of continuous learning and innovation within the university.', 'SEMINAR', 'PAST', '2023-11-16', 'Industrial Visit', 'Empowering Minds: Exploring Machine Learning Workshop at Chitkara University', 'DICE · Industry Connect', 'Completed', '', false, false, array['Industrial Visit', '2023-11-16'], array['Industry Exposure', 'Completed']),
    ('past-visit-8', 'TechQuake 2023: A Hackathon Extravaganza at Chitkara University', 'DICE, the student-led innovation hub at Chitkara University, sent a team of six students to participate in TechQuake 2023, a prestigious hackathon event. Over the course of two days, participants collaborated to develop innovative solutions to societal challenges.

The event featured keynote speeches, presentations on Open Innovation and the United Nations'' Sustainable Development Goals, and group discussions. Chitkara University''s teams, Impact Catalyst and Team Innovation Invincibles, impressed judges with their projects, with Team Innovation Invincibles receiving the Award of Honour.

TechQuake 2023 underscored the dedication of DICE at Chitkara University to fostering innovation and driving positive change.', 'SEMINAR', 'PAST', '2023-10-07', 'Industrial Visit', 'TechQuake 2023: A Hackathon Extravaganza at Chitkara University', 'DICE · Industry Connect', 'Completed', '', false, false, array['Industrial Visit', '2023-10-07'], array['Industry Exposure', 'Completed']),
    ('past-visit-9', 'Exploring Machine Learning Applications Workshop at Chitkara University', 'The Department of Interdisciplinary Courses in Engineering (DICE) at Chitkara University hosted a workshop titled Exploring Machine Learning on October 7, 2023. Led by Prof (Dr.) Rajneesh Talwar, the event highlighted the importance of machine learning in today''s technology landscape.

Dr. Satyajit Anand, an expert in the field, guided participants through various aspects of machine learning, including dataset handling, data visualization, and model building.

The interactive session concluded with attendees feeling inspired to delve deeper into the field.', 'SEMINAR', 'PAST', '2023-10-07', 'Industrial Visit', 'Exploring Machine Learning Applications Workshop at Chitkara University', 'DICE · Industry Connect', 'Completed', '', false, false, array['Industrial Visit', '2023-10-07'], array['Industry Exposure', 'Completed']),
    ('past-fdp-1', 'Emerging Interdisciplinary Technologies in Engineering 1.0', 'The Department of Interdisciplinary Courses in Engineering (DICE), Chitkara University, Punjab, successfully organized a five-day Faculty Development Programme (FDP) on “Emerging Interdisciplinary Technologies in Engineering” from June 25th to June 29th, 2024. The FDP aimed to upskill faculty in rapidly evolving technological domains through expert talks and hands-on training.The program covered a wide range of topics including the Internet of Things (IoT), Arduino-based development, Python programming, Machine Learning, Augmented and Virtual Reality (AR/VR), Teachable Machines, and Bibliometric Analysis.

Practical sessions included coding in Google Colab, developing AR projects using Unity and Vuforia, and research data analysis using Scopus, R Studio, and SciMAT. The FDP was inaugurated by Prof.

(Dr.) Rajneesh Talwar, Dean DICE, who also led multiple sessions, encouraging participants to integrate these technologies into their academic and research practices.', 'SEMINAR', 'PAST', '2024-06-25 – 2024-06-29', 'FDP', 'Chitkara University, Rajpura Campus', 'DICE · Faculty Development Program', 'Completed', '', false, false, array['Faculty Development Program', '2024-06-25 – 2024-06-29'], array['FDP Completed', 'Faculty Track']),
    ('past-fdp-2', 'Emerging Interdisciplinary Technologies in Engineering 2.0', 'The Department of Interdisciplinary Courses in Engineering (DICE), Chitkara University, Punjab, successfully organized a five-day Faculty Development Program (FDP) titled “Emerging Interdisciplinary Technologies in Engineering 2.0” from June 23rd to June 27th, 2025. The program was attended by participants from both within and outside Chitkara University.

The FDP aimed to provide in-depth theoretical understanding and hands-on exposure to some of the most rapidly and latest evolving interdisciplinary domains in engineering, such as (IoT), Python Programming, Machine Learning, (AI), Generative AI, Explainable AI (XAI), and Blockchain.The FDP was inaugurated by Prof. (Dr.) Rajneesh Talwar, Dean DICE, who also delivered multiple sessions throughout the program.', 'SEMINAR', 'PAST', '2025-06-23 – 2025-06-27', 'FDP', 'Chitkara University, Rajpura Campus', 'DICE · Faculty Development Program', 'Completed', '', false, false, array['Faculty Development Program', '2025-06-23 – 2025-06-27'], array['FDP Completed', 'Faculty Track']),
    ('past-fdp-3', 'Emerging Interdisciplinary Technologies in Engineering 3.0', 'The Department of Interdisciplinary Courses in Engineering (DICE), Chitkara University, successfully organized a Five-Day Faculty Development Program (FDP) on "Emerging Interdisciplinary Technologies in Engineering 3.0" from 29 June to 3 July 2026 in hybrid mode. The program was designed to provide faculty members, research scholars, postgraduate students, and industry professionals with comprehensive knowledge of emerging technologies through expert lectures, hands-on demonstrations, and practical learning experiences.

The FDP witnessed the enthusiastic participation of 35 faculty members, research scholars, and academicians from various institutions across India, providing a vibrant platform for interdisciplinary learning, knowledge sharing, and academic collaboration.Day 1 (29 June 2026) was dedicated to Arduino and Raspberry Pi. The inaugural session, delivered by Dr.

Manvinder Sharma, introduced participants to the fundamentals of embedded systems, Arduino, Raspberry Pi architecture, sensors, actuators, and the Internet of Things (IoT).In the afternoon session Dr. Manvinder Sharma, focused on the practical applications and use cases of Arduino through simulator-based demonstrations and hands-on activities.

Participants gained practical exposure by developing introductory embedded system projects, thereby establishing a strong foundation in embedded systems and IoT technologies.Day 2 (30 June 2026) focused on Python Programming and Its Applications. Both sessions were conducted by Dr.

Satyajit Anand, who introduced participants to Python programming fundamentals, data structures, and widely used libraries such as NumPy, Pandas, Matplotlib, and Scikit-learn. Through practical demonstrations, participants explored numerical computing, data preprocessing, data visualization, and machine learning concepts.

The sessions also included the implementation of a Support Vector Machine (SVM) classification model, enabling participants to appreciate the significance of Python in data science, artificial intelligence, and engineering applications.Day 3 (1 July 2026) was devoted to Artificial Intelligence and AI Tools. The sessions, delivered by Prof.

(Dr.) Rajneesh Talwar, provided participants with a comprehensive introduction to the principles of Artificial Intelligence, machine learning, intelligent systems, and their applications across diverse engineering domains. The resource person also demonstrated various AI tools and highlighted their practical utility in teaching, research, content generation, and decision-making.

The interactive sessions enabled participants to understand the transformative potential of AI in academia and industry.Day 4 (2 July 2026) focused on Blockchain Technology, offering participants both conceptual understanding and practical insights. The morning session, "Introduction to Blockchain," was conducted by Prof.

(Dr.) Rajneesh Talwar, who explained blockchain as a decentralized and distributed digital ledger that ensures transparency, security, and immutability of data. The session covered key concepts including the evolution of blockchain, centralized and decentralized systems, block architecture, cryptographic hashing, consensus mechanisms (Proof of Work and Proof of Stake), smart contracts, public and private blockchains, blockchain security, and future prospects.

The afternoon session, "Applications of Blockchain," was delivered by Mr. Abhinav, Founder of Stringy, who demonstrated real-world applications of blockchain technology in sectors such as finance, healthcare, supply chain management, digital identity, and decentralized applications (DApps).

The sessions effectively bridged theoretical concepts with practical industry applications.Day 5 (3 July 2026) concluded the FDP with sessions on Generative AI and Agentic AI, delivered by Prof. (Dr.) Sushil Narang, Dean–CSE AI.

The morning session introduced participants to the fundamentals of Generative AI, Large Language Models (LLMs), prompt engineering, and AI-assisted content generation for education, research, and software development. The concluding session on Agentic AI and Its Applications explored the concept of autonomous AI agents capable of planning, reasoning, and executing complex tasks with minimal human intervention.

The sessions also addressed emerging trends, ethical considerations, and the future impact of intelligent AI systems across various domains.The Faculty Development Program concluded with an interactive discussion, participant feedback, and a formal vote of thanks. With the active participation academicians and researchers from institutions across India, the FDP served as an excellent platform for professional development, interdisciplinary collaboration, and the exchange of innovative ideas.

Overall, the program successfully achieved its objective of enhancing participants understanding of emerging technologies by integrating theoretical knowledge with practical exposure. The FDP equipped participants with valuable insights into Embedded Systems, Internet of Things (IoT), Python Programming, Artificial Intelligence, Blockchain Technology, Generative AI, and Agentic AI, thereby strengthening their capabilities in teaching, research, innovation, and professional practice', 'SEMINAR', 'PAST', '2026-06-29 – 2026-07-03', 'FDP', 'Chitkara University, Rajpura Campus', 'DICE · Faculty Development Program', 'Completed', '', false, false, array['Faculty Development Program', '2026-06-29 – 2026-07-03'], array['FDP Completed', 'Faculty Track'])
on conflict (id) do update set
    description = excluded.description,
    highlights = excluded.highlights,
    outcomes = excluded.outcomes;
