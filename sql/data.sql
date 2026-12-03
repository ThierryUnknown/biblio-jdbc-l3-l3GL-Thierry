INSERT INTO category (label) VALUES
('Informatique'), ('Littérature'), ('Sciences'), ('Histoire'), ('Économie');

INSERT INTO author (last_name, first_name, nationality) VALUES
('Diop', 'Boubacar', 'Sénégalaise'), ('Sow', 'Mariama', 'Sénégalaise'),
('Camara', 'Laye', 'Guinéenne'), ('Hugo', 'Victor', 'Française'),
('Verne', 'Jules', 'Française'), ('Orwell', 'George', 'Britannique'),
('Austen', 'Jane', 'Britannique'), ('Sembène', 'Ousmane', 'Sénégalaise'),
('Achebe', 'Chinua', 'Nigériane'), ('Turing', 'Alan', 'Britannique');

INSERT INTO book (isbn, title, publication_year, publisher, page_count, total_copies, available_copies, category_id, author_id) VALUES
('9780000000001', 'Introduction à Java', 2020, 'Campus', 320, 4, 4, 1, 10),
('9780000000002', 'Bases de données', 2019, 'Campus', 280, 3, 3, 1, 10),
('9780000000003', 'Réseaux informatiques', 2021, 'TechBooks', 350, 3, 3, 1, 10),
('9780000000004', 'Algorithmique simple', 2018, 'Campus', 240, 2, 2, 1, 10),
('9780000000005', 'Programmation web', 2022, 'TechBooks', 300, 3, 3, 1, 10),
('9780000000006', 'Le monde des sciences', 2017, 'Savoir', 210, 2, 2, 3, 3),
('9780000000007', 'Mathématiques faciles', 2016, 'Savoir', 190, 2, 2, 3, 3),
('9780000000008', 'Voyage au centre de la Terre', 1864, 'Hetzel', 310, 3, 3, 2, 5),
('9780000000009', 'Les Misérables', 1862, 'A. Lacroix', 640, 3, 3, 2, 4),
('9780000000010', 'Germinal', 1885, 'Charpentier', 480, 2, 2, 2, 4),
('9780000000011', 'Une si longue lettre', 1979, 'NEA', 160, 4, 4, 2, 2),
('9780000000012', 'Le Docker noir', 1956, 'Présence Africaine', 220, 2, 2, 2, 8),
('9780000000013', 'L Enfant noir', 1953, 'Plon', 190, 3, 3, 2, 3),
('9780000000014', 'Things Fall Apart', 1958, 'Heinemann', 210, 2, 2, 2, 9),
('9780000000015', '1984', 1949, 'Secker', 328, 4, 4, 2, 6),
('9780000000016', 'Orgueil et Préjugés', 1813, 'T. Egerton', 360, 2, 2, 2, 7),
('9780000000017', 'Histoire du Sénégal', 2001, 'Savoir', 275, 2, 2, 4, 1),
('9780000000018', 'Histoire de l Afrique', 2008, 'Savoir', 320, 3, 3, 4, 8),
('9780000000019', 'Les grandes civilisations', 2012, 'Campus', 250, 2, 2, 4, 9),
('9780000000020', 'Économie pour tous', 2015, 'Campus', 230, 3, 3, 5, 1),
('9780000000021', 'Comprendre les marchés', 2016, 'Campus', 260, 2, 2, 5, 2),
('9780000000022', 'La finance au quotidien', 2020, 'Campus', 210, 2, 2, 5, 8),
('9780000000023', 'Sciences et société', 2019, 'Savoir', 310, 2, 2, 3, 3),
('9780000000024', 'Les étoiles', 2014, 'Savoir', 240, 2, 2, 3, 5),
('9780000000025', 'Programmation en C', 2011, 'TechBooks', 290, 3, 3, 1, 10),
('9780000000026', 'Sécurité informatique', 2023, 'TechBooks', 360, 2, 2, 1, 10),
('9780000000027', 'Applications mobiles', 2021, 'TechBooks', 275, 2, 2, 1, 10),
('9780000000028', 'Le dernier jour', 1829, 'Gosselin', 180, 2, 2, 2, 4),
('9780000000029', 'Nouvelles africaines', 1995, 'Présence Africaine', 200, 2, 2, 2, 9),
('9780000000030', 'La pensée économique', 2018, 'Campus', 340, 2, 2, 5, 2);

INSERT INTO student (student_number, last_name, first_name, email, program, level) VALUES
('ETU001', 'Ndiaye', 'Aminata', 'aminata.ndiaye@example.edu', 'Informatique', 'L3'),
('ETU002', 'Fall', 'Moussa', 'moussa.fall@example.edu', 'Informatique', 'L2'),
('ETU003', 'Diallo', 'Fatou', 'fatou.diallo@example.edu', 'Lettres', 'L3'),
('ETU004', 'Ba', 'Ibrahima', 'ibrahima.ba@example.edu', 'Sciences', 'M1'),
('ETU005', 'Sarr', 'Awa', 'awa.sarr@example.edu', 'Histoire', 'L1'),
('ETU006', 'Sy', 'Mamadou', 'mamadou.sy@example.edu', 'Économie', 'L2'),
('ETU007', 'Cisse', 'Marième', 'marieme.cisse@example.edu', 'Informatique', 'M2'),
('ETU008', 'Gueye', 'Ousmane', 'ousmane.gueye@example.edu', 'Lettres', 'L1'),
('ETU009', 'Kane', 'Adama', 'adama.kane@example.edu', 'Sciences', 'L3'),
('ETU010', 'Diouf', 'Ndeye', 'ndeye.diouf@example.edu', 'Économie', 'M1'),
('ETU011', 'Faye', 'Cheikh', 'cheikh.faye@example.edu', 'Histoire', 'L2'),
('ETU012', 'Lo', 'Khady', 'khady.lo@example.edu', 'Informatique', 'L1'),
('ETU013', 'Sow', 'Mame', 'mame.sow@example.edu', 'Sciences', 'M2'),
('ETU014', 'Barry', 'Amadou', 'amadou.barry@example.edu', 'Économie', 'L3'),
('ETU015', 'Thiam', 'Rokhaya', 'rokhaya.thiam@example.edu', 'Lettres', 'M1');

INSERT INTO loan (student_id, book_id, loan_date, due_date, return_date) VALUES
(1, 1, CURRENT_DATE - 40, CURRENT_DATE - 26, CURRENT_DATE - 20),
(1, 2, CURRENT_DATE - 30, CURRENT_DATE - 16, CURRENT_DATE - 10),
(2, 3, CURRENT_DATE - 5, CURRENT_DATE + 9, NULL),
(2, 4, CURRENT_DATE - 35, CURRENT_DATE - 21, CURRENT_DATE - 18),
(3, 8, CURRENT_DATE - 45, CURRENT_DATE - 31, CURRENT_DATE - 25),
(3, 9, CURRENT_DATE - 3, CURRENT_DATE + 11, NULL),
(4, 6, CURRENT_DATE - 20, CURRENT_DATE - 6, NULL),
(5, 11, CURRENT_DATE - 50, CURRENT_DATE - 36, CURRENT_DATE - 30),
(6, 15, CURRENT_DATE - 4, CURRENT_DATE + 10, NULL),
(7, 5, CURRENT_DATE - 60, CURRENT_DATE - 46, CURRENT_DATE - 40),
(8, 12, CURRENT_DATE - 25, CURRENT_DATE - 11, NULL),
(9, 17, CURRENT_DATE - 22, CURRENT_DATE - 8, CURRENT_DATE - 5),
(10, 20, CURRENT_DATE - 2, CURRENT_DATE + 12, NULL),
(11, 18, CURRENT_DATE - 33, CURRENT_DATE - 19, CURRENT_DATE - 14),
(12, 25, CURRENT_DATE - 10, CURRENT_DATE + 4, NULL),
(13, 23, CURRENT_DATE - 55, CURRENT_DATE - 41, CURRENT_DATE - 35),
(14, 21, CURRENT_DATE - 8, CURRENT_DATE + 6, NULL),
(15, 14, CURRENT_DATE - 15, CURRENT_DATE - 1, NULL),
(4, 24, CURRENT_DATE - 65, CURRENT_DATE - 51, CURRENT_DATE - 45),
(6, 30, CURRENT_DATE - 12, CURRENT_DATE + 2, NULL);

UPDATE book b
SET available_copies = total_copies - (
    SELECT COUNT(*) FROM loan l WHERE l.book_id = b.id AND l.return_date IS NULL
);
