INSERT INTO trilha (titulo, descricao, nivel, publicada) VALUES
('Java do Zero ao Backend', 'Da logica de programacao ate uma API REST profissional com Spring Boot.', 'INICIANTE', TRUE),
('Angular para Iniciantes', 'TypeScript, componentes, servicos e consumo de API.', 'INICIANTE', TRUE),
('Nuvem e DevOps', 'Docker, CI/CD, observabilidade e cloud.', 'AVANCADO', TRUE);

INSERT INTO topico (trilha_id, ordem, titulo, descricao, horas_estimadas) VALUES
(1, 1, 'Logica de programacao', 'Variaveis, condicoes, lacos e funcoes.', 10),
(1, 2, 'Orientacao a Objetos', 'Classes, encapsulamento, heranca, polimorfismo, interfaces.', 12),
(1, 3, 'Java moderno', 'Records, streams, sealed classes, pattern matching, virtual threads.', 12),
(1, 4, 'SQL e JPA', 'Modelagem relacional, JPA/Hibernate, transacoes.', 14),
(1, 5, 'Spring Boot e API REST', 'Controllers, validacao, seguranca e testes.', 20),
(2, 1, 'TypeScript essencial', 'Tipos, interfaces, modulos.', 8),
(2, 2, 'Componentes e templates', 'Standalone components, binding, controle de fluxo.', 10),
(2, 3, 'Servicos, HTTP e rotas', 'Injecao de dependencia, HttpClient, router, guards.', 12),
(3, 1, 'Linux e Git', 'Terminal, versionamento, branches.', 8),
(3, 2, 'Docker e Compose', 'Imagens, containers, redes e volumes.', 10),
(3, 3, 'CI/CD', 'Pipelines com GitHub Actions.', 8),
(3, 4, 'Cloud e observabilidade', 'Deploy em nuvem, logs, metricas e alertas.', 14);
