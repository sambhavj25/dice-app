-- =============================================================================
-- DICE App - Idempotent Seed Data (synced from DiceSampleData in DiceModels.kt)
-- Run AFTER 001_initial_schema.sql and 002_grants.sql in Supabase SQL Editor.
-- =============================================================================

-- 1. DICE Members Allowlist (grants exclusive Lab Hub member mode)
insert into public.dice_members (email, role, track, added_by)
values
    ('sehjalsaxena@chitkara.edu.in', 'Team Lead', 'Robotics & Embedded', 'Admin Seed'),
    ('sambhav@chitkara.edu.in', 'Member', 'IoT & Edge AI', 'Admin Seed'),
    ('deepak@chitkara.edu.in', 'Member', 'Hardware & VLSI', 'Admin Seed')
on conflict (email) do nothing;

-- 2. Announcements
insert into public.announcements (
    id, title, summary, body, category, priority, published_at, author, is_pinned, is_archived, is_members_only
)
values
    (
        'ann-m1',
        'Lab Component Requisition & Soldering Bay Roster',
        'Submit Bill of Materials (BOM) for Phase-2 hardware builds before Wednesday 4 PM.',
        E'Active DICE project teams can now submit BOM requests for LiPo packs, STM32/ESP32-S3 modules, and custom PCB fabrication batches.\n\nLab soldering stations and CNC beds are reserved for DICE Members from 4:30 PM to 7:00 PM on weekdays.',
        'IMPORTANT',
        'HIGH',
        'Members',
        'DICE Lab Core · Turing 108',
        true,
        false,
        true
    ),
    (
        'ann-m2',
        'Internal Prototype Review: Project Leads Sync',
        'Mandatory hardware progress check with Dr. Rajneesh Talwar at Explore Lab.',
        'All DICE project leads must bring working test rigs and updated patent/grant documentation for the bi-weekly mentor review.',
        'DEADLINES',
        'HIGH',
        '1h ago',
        'DICE Faculty Mentors',
        false,
        false,
        true
    ),
    (
        'ann-0',
        'Winter Lab Allocation & Safety Briefing',
        'Mandatory ID card & safety induction for all DICE lab members before 16 Dec.',
        E'All newly onboarded and returning DICE students must complete the winter lab safety induction before accessing soldering stations, LiPo charging bays, and CNC tools.\n\nCarry your Chitkara University ID card and collect your updated lab access sticker at Turing Block Lab 101 between 10:00 AM and 4:00 PM.',
        'IMPORTANT',
        'HIGH',
        'Pinned',
        'Dr. Rajneesh Talwar · Dean DICE',
        true,
        false,
        false
    ),
    (
        'ann-1',
        'Prototype review due Friday',
        'Upload your DECA hardware demo video before 5:00 PM.',
        E'Teams enrolled in Semester 4 DECA hardware tracks must upload a 90-second working prototype walkthrough along with their circuit schematic PDF.\n\nLate submissions will not be eligible for component reimbursement.',
        'DEADLINES',
        'HIGH',
        '2h ago',
        'DICE Evaluation Cell',
        false,
        false,
        false
    ),
    (
        'ann-2',
        'IoT kit issue window',
        'Collect ESP32 boards at Turing Block Lab 108, 2:00–4:30 PM.',
        E'Fresh stock of ESP32-S3 DevKits, DHT22 sensors, and ultrasonic modules is now available for issued teams.\n\nOne team representative must sign the inventory register with their roll number.',
        'UPDATES',
        'MEDIUM',
        '5h ago',
        'DICE Inventory Desk',
        false,
        false,
        false
    ),
    (
        'ann-3',
        'Open Lab Hours Extended for Finals',
        'Turing Block Labs 108 & 204 will remain open until 7:30 PM on weekdays.',
        'To support teams preparing for upcoming hackathons and end-semester hardware demos, extended evening access is enabled Monday through Friday.',
        'GENERAL',
        'NORMAL',
        '1d ago',
        'DICE Lab Coordinators',
        false,
        false,
        false
    ),
    (
        'ann-4',
        'Autumn Showcase Winners Announced',
        'Congratulations to Team VoltSense and Team AgroDrone for securing DICE seed grants.',
        'Thank you to all 24 student teams who presented prototypes at Exploretorium Hall.',
        'UPDATES',
        'NORMAL',
        '2w ago',
        'DICE Office · CUIET',
        false,
        true,
        false
    )
on conflict (id) do nothing;

-- 3. Events (Upcoming, Postponed, Members-Only & Past Archive)
insert into public.events (
    id, title, description, category, status, date_label, time_label, venue, organizer,
    registration_deadline, registration_url, is_featured, is_members_only, highlights, outcomes
)
values
    (
        'evt-1',
        'Embedded AI & Edge Robotics',
        E'Learn how to train lightweight computer vision models and deploy them directly on ESP32-S3 microcontrollers for real-time robotics navigation.\n\nHosted by Dr. Anupma Gupta and the DICE Robotics Club. Hardware kits will be provided at the lab; please bring your laptop with Python 3.10+ installed.',
        'WORKSHOP',
        'UPCOMING',
        '18 Dec',
        '10:00 AM',
        'Turing Block, Lab 204',
        'DICE·CUIET · Dr. Anupma Gupta',
        'Register by 16 Dec · 6:00 PM',
        'https://forms.gle/dice-embedded-ai-workshop',
        true,
        false,
        '{}',
        '{}'
    ),
    (
        'evt-2',
        'DICE Winter Hardware Sprint',
        E'A full-day rapid prototyping sprint focused on smart campus automation, energy monitoring, and assistive hardware.\n\nTeams of 2–4 students will receive microcontroller kits and mentor reviews from DICE faculty.',
        'HACKATHON',
        'UPCOMING',
        '21 Dec',
        '09:30 AM',
        'Exploretorium Hall',
        'DICE·CUIET · Innovation Cell',
        'Register by 19 Dec · 11:59 PM',
        'https://forms.gle/dice-winter-hardware-sprint',
        true,
        false,
        '{}',
        '{}'
    ),
    (
        'evt-3',
        'VLSI & FPGA Prototyping Clinic',
        E'Hands-on Verilog synthesis and timing analysis on Artix-7 FPGA boards.\n\nOpen to 2nd and 3rd year engineering students interested in digital hardware design. Rescheduled from 20 Dec to 24 Dec due to semester lab maintenance.',
        'WORKSHOP',
        'POSTPONED',
        '24 Dec',
        '02:00 PM',
        'Picasso Block, Lab 302',
        'DICE·CUIET · VLSI Lab',
        'Register by 22 Dec',
        'https://forms.gle/dice-vlsi-fpga-clinic',
        false,
        false,
        '{}',
        '{}'
    ),
    (
        'evt-4',
        'Smart Campus IoT Demo Day',
        E'Live showcase of student-built LoRaWAN environmental sensors, smart parking nodes, and lab telemetry dashboards.\n\nIncludes Q&A with industry partners and patent cell advisors.',
        'SEMINAR',
        'UPCOMING',
        '06 Jan',
        '11:00 AM',
        'Turing Block, Seminar Hall 1',
        'DICE·CUIET · IoT Guild',
        'Register by 04 Jan',
        'https://forms.gle/dice-iot-demo-day',
        false,
        false,
        '{}',
        '{}'
    ),
    (
        'evt-m1',
        'DICE Members Hardware & Patent Standup',
        'Closed-door progress sync for DICE Lab members working on funded grants, competition bots, and provisional patent filings.',
        'WORKSHOP',
        'UPCOMING',
        '19 Dec',
        '04:30 PM',
        'Turing Block, Lab 108',
        'DICE Core Team',
        'DICE Members Only',
        'https://forms.gle/dice-member-standup',
        false,
        true,
        '{}',
        '{}'
    ),
    (
        'evt-5',
        'Drone Flight & ArduPilot Calibration',
        '64 students across CSE and ECE calibrated 8 quadcopters, tuned PID loops on test rigs, and executed autonomous waypoint flights at the DICE Arena.',
        'WORKSHOP',
        'PAST',
        '14 Nov',
        '10:00 AM',
        'DICE Arena & Turing Lab 108',
        'DICE·CUIET · Robotics Club',
        'Closed',
        'https://forms.gle/dice-drone-calibration',
        false,
        false,
        array['Live Pixhawk & ArduPilot telemetry walkthrough', 'Hands-on ESC calibration and propeller safety checks', 'Outdoor autonomous square-mission flight demo'],
        array['64 Attendees', '8 Drones Calibrated', '3 New Robotics Leads Selected']
    ),
    (
        'evt-6',
        'Autumn EV & Battery Ideathon',
        'An 8-hour hardware & software ideathon where 18 interdisciplinary teams prototyped CAN-bus BMS dashboards and thermal runaway alerts.',
        'HACKATHON',
        'PAST',
        '22 Oct',
        '09:00 AM',
        'Exploretorium Hall',
        'DICE·CUIET · EV Lab',
        'Closed',
        'https://forms.gle/dice-ev-ideathon',
        false,
        false,
        array['Keynote by EV powertrain industry mentors', 'Live CAN-bus sensor bench judging', 'Seed grant pitch finale at Exploretorium'],
        array['92 Participants', '18 Prototypes Pitched', '₹30,000 Seed Grants Awarded']
    ),
    (
        'evt-7',
        'Patent Filing & Hardware IP Clinic',
        'Students learned how to convert semester hardware builds into provisional patent filings with live prior-art search demonstrations.',
        'SEMINAR',
        'PAST',
        '05 Oct',
        '11:00 AM',
        'Turing Block, Seminar Hall 1',
        'DICE·CUIET · IPR Cell',
        'Closed',
        'https://forms.gle/dice-ip-clinic',
        false,
        false,
        array['Prior-art database search workshop', 'Case study of DICE EV Battery Telemetry patent', '1-on-1 abstract review for 12 student teams'],
        array['110 Attendees', '12 Abstracts Reviewed', '4 Provisional Filings Initiated']
    )
on conflict (id) do nothing;

-- 4. Projects
insert into public.projects (id, title, domain, lead_name, description, tech_stack, is_open_for_applications)
values
    (
        'prj-1',
        'EV Battery Thermal Telemetry',
        'Grant · Patent Filed',
        'Dr. R. Sharma',
        'Real-time CAN bus sensor array for two-wheeler electric packs.',
        array['Embedded C', 'PCB Design'],
        true
    ),
    (
        'prj-2',
        'Autonomous Campus Drone',
        'Robotics Lab',
        'Dr. Anupma Gupta',
        'Vision-guided quadcopter for agricultural field mapping.',
        array['Computer Vision', 'ROS2'],
        true
    ),
    (
        'prj-3',
        'Haptic Sign-Language Glove',
        'Assistive IoT',
        'Prof. K. Mehta',
        'Flex-sensor wearable translating gestures into spoken audio.',
        array['Team Full'],
        false
    )
on conflict (id) do nothing;

-- 5. Opportunities
insert into public.opportunities (
    id, title, organization, category, domain, eligibility, deadline_label, expires_at_millis, apply_url, description
)
values
    (
        'opp-1',
        'DICE Undergraduate Research Fellowship',
        'DICE Research Cell · CUIET',
        'RESEARCH',
        'Robotics & Drones',
        'B.E. 2nd & 3rd Year (CGPA >= 7.5)',
        'Apply by 28 Dec 2026',
        1798482600000,
        'https://forms.gle/dice-research-fellowship',
        'Work 1-on-1 with DICE faculty leads on publishable hardware/AI systems, with lab access, component grants up to ₹15,000, and patent filing support.'
    ),
    (
        'opp-2',
        'National Smart Mobility Hackathon',
        'Chitkara x Industry Partners',
        'HACKATHONS',
        'EV & Power Systems',
        'Teams of 2–4 · All Engineering Branches',
        'Apply by 24 Dec 2026',
        1798137000000,
        'https://forms.gle/dice-smart-mobility-hack',
        'Build smart two-wheeler BMS, road-safety vision, or V2X IoT prototypes. Top 3 teams receive cash prizes and pre-incubation at DICE.'
    ),
    (
        'opp-3',
        'Embedded Firmware & IoT Intern',
        'Bosch Mobility Lab (Partner)',
        'INTERNSHIPS',
        'Embedded Systems',
        'B.E. 3rd Year CSE / ECE / EE',
        'Apply by 05 Jan 2027',
        1799173800000,
        'https://forms.gle/dice-bosch-iot-intern',
        'Hands-on automotive sensor calibration, RTOS task scheduling, and hardware-in-the-loop testing with DICE industry partners.'
    ),
    (
        'opp-4',
        'Robocon India · Autonomous Bot Trials',
        'DICE Robotics Guild',
        'COMPETITIONS',
        'Robotics & Drones',
        'All Undergraduate Years · Portfolio Required',
        'Apply by 22 Dec 2026',
        1797964200000,
        'https://forms.gle/dice-robocon-trials',
        'Open trials for mechanical CAD designers, PCB layout engineers, and ROS2 vision programmers for the 2027 Robocon squad.'
    ),
    (
        'opp-5',
        'Chitkara Hardware Innovation Fellow',
        'CURIN & DICE',
        'FELLOWSHIPS',
        'Patent & Grants',
        'Students with 1+ Working Prototype',
        'Apply by 10 Jan 2027',
        1799605800000,
        'https://forms.gle/dice-innovation-fellow',
        'Includes dedicated workbench at Turing Block, IPR filing fee waiver, and mentorship from startup founders.'
    ),
    (
        'opp-6',
        'PCB Design & KiCad Fabrication Bootcamp',
        'DICE Electronics Lab',
        'WORKSHOPS',
        'VLSI & FPGA',
        '1st & 2nd Year Students',
        'Apply by 26 Dec 2026',
        1798309800000,
        'https://forms.gle/dice-kicad-bootcamp',
        'Design your own ESP32 carrier board and get your first batch fabricated through the DICE lab quota.'
    )
on conflict (id) do nothing;

-- 6. Achievements / Hall of Fame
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

-- 7. Notifications
insert into public.notifications (
    id, title, body, type, target_id, timestamp_label, is_members_only
)
values
    (
        'not-m1',
        'Members Only: Lab BOM Requisition Open',
        'Submit Phase-2 hardware BOM before Wednesday 4 PM at Turing Lab 108.',
        'ANNOUNCEMENT',
        'ann-m1',
        '15m ago',
        true
    ),
    (
        'not-1',
        'Schedule Update: VLSI & FPGA Clinic',
        'Rescheduled from 20 Dec to 24 Dec (2:00 PM) at Picasso Block Lab 302.',
        'ALERT',
        'evt-3',
        '30m ago',
        false
    ),
    (
        'not-2',
        'New Announcement: Winter Lab Briefing',
        'Mandatory ID card & safety induction before 16 Dec at Lab 101.',
        'ANNOUNCEMENT',
        'ann-0',
        '2h ago',
        false
    ),
    (
        'not-3',
        'Deadline Soon: Robocon Bot Trials',
        'Applications close on 22 Dec 2026. Submit your portfolio link.',
        'DEADLINE',
        'opp-4',
        '4h ago',
        false
    ),
    (
        'not-4',
        'New Event: Embedded AI & Edge Robotics',
        '18 Dec · 10:00 AM at Turing Block Lab 204. Seats filling fast.',
        'EVENT',
        'evt-1',
        '1d ago',
        false
    ),
    (
        'not-5',
        'Reminder: DICE Winter Hardware Sprint',
        'Starts 21 Dec at 09:30 AM in Exploretorium Hall.',
        'REMINDER',
        'evt-2',
        '2d ago',
        false
    )
on conflict (id) do nothing;
