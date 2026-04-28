USE user_system;

UPDATE user 
SET password = '$2a$10$pVCiPe3VH1dNNsAhjZWSEejjHd6/M4OmL/GF24of.lt2VQGH5lye6' 
WHERE username = 'admin';

SELECT id, username, password, role FROM user WHERE username = 'admin';
