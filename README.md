HelpDesk — Sistema de Chamados

Aplicação desktop para abertura, acompanhamento e gerenciamento de chamados de suporte, desenvolvida em Java Swing com banco de dados MySQL, seguindo o padrão MVC.

Projeto acadêmico — Engenharia de Software · Centro Universitário União das Américas Descomplica (Foz do Iguaçu – PR)

Sobre o projeto

O HelpDesk permite que funcionários de uma empresa abram chamados para o suporte, que técnicos atendam e respondam esses chamados, e que administradores gerenciem usuários, setores, empresas e acompanhem relatórios e indicadores.

Funcionalidades
Login com senha criptografada (hash SHA-256) e controle de acesso por perfil
Dashboard com gráficos (JFreeChart) alimentados por consultas SQL
Chamados: listagem, detalhe, respostas e mudança de status
Gerenciar usuários (CRUD)
Gerenciar setores e empresas (CRUD) com preenchimento automático de endereço via ViaCEP
Relatórios com processamento em segundo plano (SwingWorker + JProgressBar)
Auditoria: logs de alterações via triggers (tb_log_auditoria), visíveis apenas para administradores
Perfis de acesso
Perfil	Descrição
Funcionário	Abre e acompanha os próprios chamados
Técnico	Atende e responde chamados
Administrador	Gerencia usuários, setores, empresas, relatórios e logs de auditoria
Status do chamado

ABERTO → EM ATENDIMENTO → ENCERRADO

Também podem ocorrer os status CANCELADO e ARQUIVADO.

Telas
Tela	Descrição
Login	Autenticação do usuário
Dashboard	Visão geral e gráficos

Tecnologias
Java (Swing / NetBeans)
MySQL (via JDBC)
JFreeChart — gráficos do dashboard
ViaCEP — consulta de endereço por CEP
UML / DER — modelagem
Chamados	Lista de chamados
Detalhe do chamado	Informações e respostas de um chamado
Gerenciar usuários	Cadastro e manutenção de usuários
Gerenciar setores/empresa	Cadastro de setores e empresas (com ViaCEP)
Relatórios	Geração de relatórios
