-- =====================================================================
-- Cutuca - dados de exemplo para a apresentação
-- ATENÇÃO: apaga TODOS os dados atuais antes de inserir.
-- Senha de todos os usuários: 123456
-- Rodar com:  mysql -u root cutuca < src/main/resources/seed.sql
-- =====================================================================

DELETE FROM post_grupo;
DELETE FROM grupo_membro;
DELETE FROM grupo;
DELETE FROM recado;
DELETE FROM checkin;
DELETE FROM conexao;
DELETE FROM dia_descanso;
DELETE FROM usuario;

INSERT INTO usuario (nome, email, senha_hash, data_cadastro) VALUES
    ('Ana Lima',     'ana@email.com',   SHA2('123456', 256), CURDATE() - INTERVAL 30 DAY),
    ('Bruno Souza',  'bruno@email.com', SHA2('123456', 256), CURDATE() - INTERVAL 28 DAY),
    ('Carla Mendes', 'carla@email.com', SHA2('123456', 256), CURDATE() - INTERVAL 25 DAY),
    ('Diego Rocha',  'diego@email.com', SHA2('123456', 256), CURDATE() - INTERVAL 20 DAY),
    ('Elisa Torres', 'elisa@email.com', SHA2('123456', 256), CURDATE() - INTERVAL 10 DAY);

SET @ana   = (SELECT id FROM usuario WHERE email = 'ana@email.com');
SET @bruno = (SELECT id FROM usuario WHERE email = 'bruno@email.com');
SET @carla = (SELECT id FROM usuario WHERE email = 'carla@email.com');
SET @diego = (SELECT id FROM usuario WHERE email = 'diego@email.com');
SET @elisa = (SELECT id FROM usuario WHERE email = 'elisa@email.com');

INSERT INTO dia_descanso (usuario_id, dia_semana) VALUES
    (@carla, 'SUNDAY'),
    (@diego, UPPER(DAYNAME(CURDATE()))),
    (@elisa, 'SATURDAY'),
    (@elisa, 'SUNDAY');

INSERT INTO conexao (usuario_id, amigo_id) VALUES
    (@ana,   @bruno),
    (@ana,   @carla),
    (@diego, @ana),
    (@bruno, @carla),
    (@diego, @elisa);

INSERT INTO checkin (usuario_id, data, hora) VALUES
    (@bruno, CURDATE(),                     '06:10:00'),
    (@bruno, CURDATE() - INTERVAL 1 DAY,    '06:05:00'),
    (@bruno, CURDATE() - INTERVAL 2 DAY,    '06:20:00'),
    (@bruno, CURDATE() - INTERVAL 3 DAY,    '06:15:00'),
    (@bruno, CURDATE() - INTERVAL 4 DAY,    '06:00:00'),
    (@bruno, CURDATE() - INTERVAL 5 DAY,    '06:30:00'),

    (@ana,   CURDATE() - INTERVAL 2 DAY,    '07:30:00'),
    (@ana,   CURDATE() - INTERVAL 3 DAY,    '18:45:00'),
    (@ana,   CURDATE() - INTERVAL 5 DAY,    '07:10:00'),
    (@ana,   CURDATE() - INTERVAL 6 DAY,    '19:00:00'),

    (@diego, CURDATE() - INTERVAL 1 DAY,    '17:00:00'),
    (@diego, CURDATE() - INTERVAL 3 DAY,    '17:20:00'),
    (@diego, CURDATE() - INTERVAL 4 DAY,    '16:50:00'),

    (@carla, CURDATE() - INTERVAL 2 DAY,    '12:00:00'),
    (@carla, CURDATE() - INTERVAL 6 DAY,    '12:15:00'),

    (@elisa, CURDATE() - INTERVAL 1 DAY,    '08:00:00'),
    (@elisa, CURDATE() - INTERVAL 2 DAY,    '08:10:00');

INSERT INTO recado (autor_id, destinatario_id, texto, data_hora) VALUES
    (@bruno, @ana,   'Ana, cadê você? A academia sentiu sua falta hoje!', NOW() - INTERVAL 1 DAY),
    (@carla, @ana,   'Bora amanhã cedo? Eu passo aí 6h!',                 NOW() - INTERVAL 1 DAY + INTERVAL 2 HOUR),
    (@ana,   @carla, 'Carla, o supino tá te esperando.',                  NOW() - INTERVAL 4 DAY),
    (@diego, @ana,   'Semana passada você sumiu, hein!',                  NOW() - INTERVAL 4 DAY);

INSERT INTO grupo (nome, descricao) VALUES
    ('Turma das 6h',       'Quem treina antes do trabalho'),
    ('Corrida de Domingo', 'Corrida na orla, 7h');

SET @turma   = (SELECT id FROM grupo WHERE nome = 'Turma das 6h');
SET @corrida = (SELECT id FROM grupo WHERE nome = 'Corrida de Domingo');

INSERT INTO grupo_membro (grupo_id, usuario_id) VALUES
    (@turma,   @ana),
    (@turma,   @bruno),
    (@turma,   @carla),
    (@corrida, @diego),
    (@corrida, @elisa);

INSERT INTO post_grupo (grupo_id, autor_id, texto, data_hora) VALUES
    (@turma,   @bruno, 'Seis dias seguidos! Quem me alcança?',      NOW() - INTERVAL 3 HOUR),
    (@turma,   @ana,   'Amanhã eu volto, pode me esperar.',         NOW() - INTERVAL 1 DAY),
    (@turma,   @carla, 'Alguém tem indicação de tênis de treino?',  NOW() - INTERVAL 2 DAY),
    (@corrida, @diego, 'Domingo tem 5 km, todo mundo confirmado?',  NOW() - INTERVAL 2 DAY),
    (@corrida, @elisa, 'Confirmada!',                               NOW() - INTERVAL 1 DAY);