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
