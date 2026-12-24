-- Inserção de Cursos Oficiais
INSERT INTO courses (id, title, description, target_cefr_level, sort_order, is_published)
VALUES 
('c0000001-0000-0000-0000-000000000001', 'Everyday Fluency & Conversational Mastery', 'Domine interações essenciais da vida cotidiana: cafés, aeroportos, hotéis e conversas espontâneas com nativos.', 'A2', 1, TRUE),
('c0000002-0000-0000-0000-000000000002', 'Professional & Academic English for Global Careers', 'Comunicação executiva de alto impacto para reuniões globais, negociações, apresentações e liderança técnica.', 'B2', 2, TRUE)
ON CONFLICT (id) DO NOTHING;

-- Inserção de Módulos
INSERT INTO modules (id, course_id, title, description, sort_order)
VALUES
('b0000001-0000-0000-0000-000000000001', 'c0000001-0000-0000-0000-000000000001', 'Arrival & City Navigation', 'Aprenda a se virar com confiança imediata ao desembarcar em qualquer cidade de língua inglesa.', 1),
('b0000002-0000-0000-0000-000000000001', 'c0000001-0000-0000-0000-000000000001', 'Social Connections & Everyday Conversations', 'Conecte-se com pessoas reais, faça amigos e mantenha diálogos naturais sobre sua rotina e interesses.', 2),
('b0000003-0000-0000-0000-000000000002', 'c0000002-0000-0000-0000-000000000002', 'High-Impact Workplace Communication', 'Participe ativamente de reuniões internacionais, standups ágeis e discussões estratégicas de produto.', 1),
('b0000004-0000-0000-0000-000000000002', 'c0000002-0000-0000-0000-000000000002', 'Negotiation, Objections & Pitching', 'Aprenda a defender suas ideias, negociar prazos com elegância e lidar com objeções difíceis.', 2)
ON CONFLICT (id) DO NOTHING;

-- Inserção de Lições
INSERT INTO lessons (id, module_id, title, context_scenario, estimated_duration_min, sort_order, is_published)
VALUES
-- Lição 1
('d0000001-0000-0000-0000-000000000001', 'b0000001-0000-0000-0000-000000000001', 'Ordering Coffee at Grafton Street', 'Você acabou de pousar em Dublin e foi a uma cafeteria próxima à Grafton Street. Seu objetivo é pedir um café, escolher o tipo de leite e pedir para viagem de maneira educada.', 15, 1, TRUE),
-- Lição 2
('d0000002-0000-0000-0000-000000000001', 'b0000001-0000-0000-0000-000000000001', 'Checking into Temple Bar Hotel', 'Você chega à recepção do hotel após uma longa viagem. Precisa confirmar sua reserva, pedir a senha do Wi-Fi e saber o horário do café da manhã.', 15, 2, TRUE),
-- Lição 3
('d0000003-0000-0000-0000-000000000002', 'b0000002-0000-0000-0000-000000000001', 'Making Small Talk at an International Meetup', 'Você está em um evento de networking em Londres. Quebre o gelo com outros participantes falando de onde veio e o que faz sem soar ensaiado.', 20, 1, TRUE),
-- Lição 4
('d0000004-0000-0000-0000-000000000003', 'b0000003-0000-0000-0000-000000000002', 'Leading an Agile Standup & Status Updates', 'Você é responsável por atualizar o time de engenharia distribuído sobre o progresso da sprint, dependências de arquitetura e impedimentos (blockers).', 20, 1, TRUE),
-- Lição 5
('d0000005-0000-0000-0000-000000000004', 'b0000004-0000-0000-0000-000000000002', 'Handling Client Objections & Deadlines', 'O cliente pediu uma mudança de escopo inesperada na reta final. Responda diplomaticamente preservando a relação comercial e o cronograma.', 25, 1, TRUE)
ON CONFLICT (id) DO NOTHING;

-- Inserção de Passos da Lição 1 (Ordering Coffee)
INSERT INTO lesson_steps (id, lesson_id, step_type, step_order, title, content_text, audio_asset_url, payload)
VALUES
('e0000001-0000-0000-0000-000000000001', 'd0000001-0000-0000-0000-000000000001', 'CONTEXT_SETTING', 1, 'Contexto e Meta Comunicativa', 'Você está em uma cafeteria no centro de Dublin. Em vez de traduzir mentalmente "Eu quero um café", você aprenderá a usar "I''d like to have..." de maneira polida e natural.', NULL, '{}'::jsonb),
('e0000002-0000-0000-0000-000000000001', 'd0000001-0000-0000-0000-000000000001', 'DIALOGUE_LISTENING', 2, 'Diálogo Nativo Imersivo', 'Barista: Hi there! What can I get for you today?\nCustomer: Hello! I''d like to have a flat white with oat milk, to go, please.\nBarista: Perfect. That''ll be €4.20.\nCustomer: Here''s a five. You can keep the change!', NULL, '{"chunks": [{"expr": "I''d like to have", "trans": "Eu gostaria de pedir/tomar"}, {"expr": "to go", "trans": "para viagem"}, {"expr": "keep the change", "trans": "fique com o troco"}]}'::jsonb),
('e0000003-0000-0000-0000-000000000001', 'd0000001-0000-0000-0000-000000000001', 'COMPREHENSION_CHECK', 3, 'Verificação de Significado', 'Qual é a melhor tradução comunicativa para "keep the change"?', NULL, '{"question": "Qual é a melhor tradução comunicativa para \"keep the change\"?", "options": ["Fique com o troco.", "Guarde o recibo.", "Troque o café por favor.", "O café está muito caro."], "correctIndex": 0, "explanation": "\"Keep the change\" é a forma natural e comum em países de língua inglesa para dispensar o troco."}'::jsonb),
('e0000004-0000-0000-0000-000000000001', 'd0000001-0000-0000-0000-000000000001', 'GUIDED_PRODUCTION', 4, 'Produção Ativa', 'Como você pediria um cappuccino grande com leite desnatado para viagem?', NULL, '{"targetExpression": "I''d like to have a large cappuccino with skim milk, to go, please."}'::jsonb)
ON CONFLICT (id) DO NOTHING;

-- Inserção de Passos da Lição 2 (Checking into Hotel)
INSERT INTO lesson_steps (id, lesson_id, step_type, step_order, title, content_text, audio_asset_url, payload)
VALUES
('e0000005-0000-0000-0000-000000000002', 'd0000002-0000-0000-0000-000000000001', 'CONTEXT_SETTING', 1, 'Chegando ao Hotel', 'Você acabou de chegar ao Temple Bar Hotel em Dublin com suas malas. Aprenda o vocabulário para fazer check-in sem hesitação.', NULL, '{}'::jsonb),
('e0000006-0000-0000-0000-000000000002', 'd0000002-0000-0000-0000-000000000001', 'DIALOGUE_LISTENING', 2, 'Diálogo na Recepção', 'Receptionist: Welcome! Checking in?\nGuest: Yes, I have a reservation under Pedro Silva for three nights.\nReceptionist: Excellent. Could I see your passport and a credit card for the deposit?\nGuest: Here you go. By the way, what time is breakfast served?\nReceptionist: Breakfast is on the first floor from 7:00 to 10:30 AM.', NULL, '{"chunks": [{"expr": "under Pedro Silva", "trans": "em nome de Pedro Silva"}, {"expr": "Here you go", "trans": "Aqui está"}, {"expr": "By the way", "trans": "A propósito / por falar nisso"}]}'::jsonb),
('e0000007-0000-0000-0000-000000000002', 'd0000002-0000-0000-0000-000000000001', 'COMPREHENSION_CHECK', 3, 'Verificação de Significado', 'O que significa a expressão "Here you go" ao entregar algo a alguém?', NULL, '{"question": "O que significa \"Here you go\" quando você entrega um objeto?", "options": ["Aqui está / tome aqui.", "Onde fica a saída?", "Vá embora por favor.", "Não tenho dinheiro."], "correctIndex": 0, "explanation": "\"Here you go\" ou \"Here you are\" é a forma mais simpática e natural de entregar algo a alguém."}'::jsonb)
ON CONFLICT (id) DO NOTHING;

-- Inserção de Passos da Lição 4 (Agile Standup)
INSERT INTO lesson_steps (id, lesson_id, step_type, step_order, title, content_text, audio_asset_url, payload)
VALUES
('e0000008-0000-0000-0000-000000000004', 'd0000004-0000-0000-0000-000000000003', 'CONTEXT_SETTING', 1, 'Contexto Profissional', 'Atualizar a equipe em um daily standup internacional com objetividade e vocabulário técnico preciso.', NULL, '{}'::jsonb),
('e0000009-0000-0000-0000-000000000004', 'd0000004-0000-0000-0000-000000000003', 'DIALOGUE_LISTENING', 2, 'Atualização de Sprint', 'Scrum Master: Alex, what''s on your plate today?\nAlex: Yesterday I finished the payment gateway refactoring. Today I''m focusing on the webhook integration tests. No blockers on my end, but I''ll need a quick code review from Sarah before merging.', NULL, '{"chunks": [{"expr": "on your plate", "trans": "nas suas tarefas / sob sua responsabilidade"}, {"expr": "blockers", "trans": "impedimentos / travamentos"}, {"expr": "on my end", "trans": "da minha parte / do meu lado"}]}'::jsonb),
('e0000010-0000-0000-0000-000000000004', 'd0000004-0000-0000-0000-000000000003', 'COMPREHENSION_CHECK', 3, 'Terminologia Ágil', 'Quando alguém diz "No blockers on my end", significa que:', NULL, '{"question": "O que significa \"No blockers on my end\"?", "options": ["Não há nada travando o meu progresso da minha parte.", "O sistema de login foi bloqueado para todos.", "Eu cancelei a reunião de hoje.", "Estou sem internet."], "correctIndex": 0, "explanation": "\"Blocker\" em ambientes ágeis internacionais é qualquer impedimento externo ou técnico que impeça você de avançar."}'::jsonb)
ON CONFLICT (id) DO NOTHING;
