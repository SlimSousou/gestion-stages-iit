INSERT INTO teachers (id, first_name, last_name, email)
VALUES (1, 'Sami', 'Ben Ali', 'sami@example.org');
INSERT INTO teachers (id, first_name, last_name, email)
VALUES (2, 'Leila', 'Haddad', 'leila@example.org');

INSERT INTO companies (id, name, address, contact_email)
VALUES (1, 'Atelier numerique', 'Sfax', 'contact@example.org');
INSERT INTO companies (id, name, address, contact_email)
VALUES (2, 'Studio Horizon', 'Tunis', 'horizon@example.org');

INSERT INTO students (id, student_number, first_name, last_name, email, assigned_teacher_id)
VALUES (1, 'DEMO01', 'Ines', 'Mansour', 'ines@example.org', 1);
INSERT INTO students (id, student_number, first_name, last_name, email, assigned_teacher_id)
VALUES (2, 'DEMO02', 'Nour', 'Trabelsi', 'nour@example.org', 2);
INSERT INTO students (id, student_number, first_name, last_name, email, assigned_teacher_id)
VALUES (3, 'DEMO03', 'Youssef', 'Ben Salem', 'youssef@example.org', 1);

INSERT INTO internships (id, title, academic_year, start_date, end_date, status, student_id, teacher_id, company_id)
VALUES (1, 'Portail de reservation', '2026-2027', '2027-01-04', '2027-06-30', 'PLANNED', 1, 1, 1);
INSERT INTO internships (id, title, academic_year, start_date, end_date, status, student_id, teacher_id, company_id)
VALUES (2, 'Application mobile de suivi', '2026-2027', '2027-01-11', '2027-06-18', 'IN_PROGRESS', 2, 2, 2);
INSERT INTO internships (id, title, academic_year, start_date, end_date, status, student_id, teacher_id, company_id)
VALUES (3, 'Plateforme de gestion RH', '2026-2027', '2027-02-01', '2027-07-15', 'PLANNED', 3, 1, 1);
