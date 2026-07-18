

CREATE TABLE IF NOT EXISTS Students (
    id_student INT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(100),
    prenom VARCHAR(100),
    email VARCHAR(150) UNIQUE,
    cin VARCHAR(50) UNIQUE,
    filiere VARCHAR(100),
    telephone VARCHAR(20),
    statut VARCHAR(50) DEFAULT 'Actif',
    date_naissance DATE,
    annee_scolaire VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS Phones (
    id_phone INT AUTO_INCREMENT PRIMARY KEY,
    id_student INT,
    type ENUM('perso', 'parent'),
    number VARCHAR(20),
    FOREIGN KEY (id_student) REFERENCES Students(id_student) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS Documents (
    id_doc INT AUTO_INCREMENT PRIMARY KEY,
    id_student INT,
    nom VARCHAR(255),
    type VARCHAR(50),
    statut VARCHAR(50),
    file_path TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_student) REFERENCES Students(id_student) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS Filieres (
    id_f INT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(150),
    prix DECIMAL(10,2),
    duree INT
);

CREATE TABLE IF NOT EXISTS Affectations (
    id_affectation INT AUTO_INCREMENT PRIMARY KEY,
    id_student INT,
    id_f INT,
    annee YEAR,
    modalite ENUM('monthly', 'quarterly', 'yearly'),
    status ENUM('Active', 'Graduated', 'Dropped'),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_student) REFERENCES Students(id_student),
    FOREIGN KEY (id_f) REFERENCES Filieres(id_f)
);

CREATE TABLE IF NOT EXISTS Paiements (
    id_paiement INT AUTO_INCREMENT PRIMARY KEY,
    id_affectation INT,
    date_paiement DATE,
    montant DECIMAL(10,2),
    status ENUM('paid', 'pending', 'late'),
    methode ENUM('cash', 'virement', 'carte'),
    recu TEXT,
    FOREIGN KEY (id_affectation) REFERENCES Affectations(id_affectation)
);