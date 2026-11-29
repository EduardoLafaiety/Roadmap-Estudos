# 15 - Computação em Nuvem

**Objetivo:** entender os serviços de nuvem e publicar o projeto com custo baixo.

## 1. O que é nuvem?

Alugar infraestrutura (servidores, rede, bancos) **sob demanda**, pagando pelo uso, em vez de comprar hardware.

Benefícios: elasticidade, escala global, sem manutenção de hardware, serviços gerenciados.
Riscos: custo mal controlado, dependência de fornecedor (*lock-in*), responsabilidade de segurança compartilhada.

## 2. Modelos de serviço

| Modelo | Você gerencia | Exemplo |
|---|---|---|
| **IaaS** | SO, runtime, app | EC2, Compute Engine, VMs |
| **PaaS** | só a app | App Service, Cloud Run, Elastic Beanstalk, Render |
| **SaaS** | nada (usa) | Gmail, GitHub |
| **FaaS/Serverless** | só funções | Lambda, Cloud Functions |

## 3. Principais provedores e equivalências

| Necessidade | AWS | Azure | Google Cloud |
|---|---|---|---|
| VM | EC2 | Virtual Machines | Compute Engine |
| Container gerenciado | ECS / Fargate | Container Apps | **Cloud Run** |
| Kubernetes | EKS | AKS | GKE |
| Banco relacional | RDS | Azure Database | Cloud SQL |
| Arquivos (objetos) | S3 | Blob Storage | Cloud Storage |
| Fila/mensageria | SQS / SNS | Service Bus | Pub/Sub |
| Segredos | Secrets Manager | Key Vault | Secret Manager |
| Registry de imagens | ECR | ACR | Artifact Registry |
| DNS | Route 53 | DNS | Cloud DNS |
| Identidade | IAM | Entra ID | IAM |

## 4. Conceitos que aparecem em toda nuvem

- **Região e zona de disponibilidade (AZ)**: datacenters; espalhe em AZs para tolerar falhas.
- **VPC / rede privada**: isole o banco da internet; só o backend o acessa.
- **IAM**: *princípio do menor privilégio* - cada serviço só tem as permissões de que precisa.
- **Load balancer**: distribui tráfego entre instâncias e faz health checks.
- **Auto scaling**: aumenta/diminui instâncias conforme a carga.
- **CDN**: cache de arquivos estáticos próximo do usuário (o front Angular).
- **Object storage**: guardar arquivos (certificados em PDF, imagens).
- **Modelo de responsabilidade compartilhada**: o provedor protege a nuvem; **você** protege o que coloca nela.

## 5. Arquitetura-alvo para este projeto

```
Usuário ─► CDN/Static hosting (Angular)
        └► Load Balancer (HTTPS) ─► Containers do backend (2+ réplicas, auto scaling)
                                         │ (rede privada)
                                         └► PostgreSQL gerenciado (backup automático)
        Segredos: Secret Manager   Logs/Métricas: serviço de observabilidade
        Imagens: Registry          Infra: Terraform
```

## 6. Plano de deploy simples e barato

1. Envie as imagens para um registry (CI, apostila 14).
2. Crie um **banco gerenciado** (ou use camada gratuita de Neon/Supabase/Cloud SQL).
3. Rode o backend como **container gerenciado** (Cloud Run, Azure Container Apps ou Render), com variáveis: `SPRING_PROFILES_ACTIVE=prod`, `DB_URL`, `DB_USER`, `DB_PASSWORD`, `JWT_SECRET`, `CORS_ORIGENS`.
4. Publique o frontend (build do Angular) em hospedagem estática com CDN, e ajuste a URL da API.
5. Configure domínio + HTTPS.
6. Configure alertas de custo e de erro.

> **Custos:** sempre crie **alerta de orçamento** antes de qualquer coisa. Desligue recursos de estudo ao terminar.

## 7. Infraestrutura como Código (IaC)

Descrever infra em arquivos versionados (Terraform, CloudFormation, Pulumi): repetível, revisável e auditável.

```hcl
resource "aws_s3_bucket" "certificados" { bucket = "roadmap-certificados" }
```
Fluxo: `terraform plan` (mostra o que mudará) → `terraform apply`.

## 8. 12-Factor App (princípios de apps de nuvem)

Config por **ambiente** ✔, logs em stdout ✔, processos *stateless* ✔, dependências declaradas ✔ (Maven/npm), backing services (banco) como recurso anexado ✔, paridade dev/prod (Docker) ✔. O projeto já segue vários.

## 9. Segurança e custos na nuvem

- MFA em todas as contas; nunca use a conta raiz no dia a dia.
- Chaves de acesso nunca no Git; prefira identidades temporárias/roles.
- Banco **sem IP público**.
- Backups e teste de restauração.
- Tags de recursos para rastrear custo.

## 10. Exercícios

1. Crie conta gratuita em um provedor, configure MFA e alerta de orçamento.
2. Faça o deploy do backend em um serviço de containers e acesse `/actuator/health`.
3. Publique o front e conecte ao backend (ajuste CORS).
4. Desenhe (papel ou draw.io) a arquitetura-alvo e liste o que cada seta representa.
5. Escreva um Terraform mínimo que cria um bucket e destrua depois.
6. Estime o custo mensal de rodar 2 instâncias + banco pequeno (calculadora do provedor).

## Certificações úteis (opcional)

AWS Cloud Practitioner → Solutions Architect Associate; Azure AZ-900 → AZ-204; Google Associate Cloud Engineer.

## Checklist

- [ ] Diferencio IaaS, PaaS e SaaS
- [ ] Sei o que é VPC, IAM e load balancer
- [ ] Fiz um deploy real (mesmo que pequeno)
