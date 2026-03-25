# 📬 Integração ViaCEP para ERP Sankhya

Esta é uma **Ação de Rotina Java** desenvolvida para o ecossistema Sankhya. Ela automatiza a busca de endereços através da API pública do **ViaCEP**, contando com uma lógica de persistência para evitar duplicidade de registros.

## 🚀 Funcionalidades

- **Consulta REST:** Consome a API do ViaCEP via HTTP GET.
- **Lógica de Upsert:** 
  - Se o CEP já existe na tabela `AD_VIACEP`, o registro é **atualizado** (`FluidUpdateVO`).
  - Se o CEP é novo, um **novo registro** é criado (`FluidCreateVO`).
- **Validação de Entrada:** Limpeza automática de máscaras (pontos e hifens) e validação de comprimento do CEP.

## 🏗️ Estrutura do Código

O código foi modularizado para facilitar a manutenção:

| Método | Responsabilidade |
| :--- | :--- |
| `doAction` | Orquestrador principal da rotina (Entrada -> Consulta -> Persistência). |
| `consultarViaCep` | Gerencia a conexão de rede e o timeout (5s) com a API externa. |
| `buscarCepLocal` | Realiza a busca no banco de dados utilizando `JapeFactory.findOne`. |
| `preencherCampos` | Método polimórfico que popula os dados tanto em objetos de criação quanto de atualização. |
| `extrairCampo` | Analisador léxico que captura valores entre aspas no JSON retornado. |

## 🛠️ Configuração no Sankhya

Para a execução correta, siga os passos de configuração abaixo:

### 1. Dicionário de Dados
A tabela deve estar devidamente mapeada no **Dicionário de Dados** com a instância `AD_VIACEP`.
Os campos devem ser do tipo **Texto (Varchar)**:
- `CEP` (Recomendado: Índice de busca ou Unique)
- `LOGRADOURO`, `BAIRRO`, `CIDADE`, `ESTADO`, `IBGE`, `COMPLEMENTO`

### 2. Botão de Ação
1. Na tela criada no Construtor de Telas, vai em **Ações** para criar o botão de ação.
2. Crie uma nova rotina do tipo **Rotina Java**.
3. No campo Módulo, selecione o módulo criado na tela Módulo Java com o arquivo .JAR.
4. No campo **Classe Java**, selecione a classe que contém o código.
5. Na aba **Parâmetros**, crie um parâmetro com o nome exato `CEP` (Tipo: Texto) e obrigatório.

## 📝 Exemplo de Resposta JSON Tratada

A rotina mapeia os campos da API para os campos da tabela da seguinte forma:
- `localidade` = `CIDADE`
- `uf` = `ESTADO`
- `logradouro` = `LOGRADOURO`

## ⚠️ Tratamento de Erros

- **CEP Inexistente:** Caso a API retorne `erro: true`, a rotina interrompe a execução e avisa o usuário.
- **Falha de Conexão:** Tratamento de `status != 200` para identificar quedas no serviço do ViaCEP.
- **Exceções de Banco:** Captura erros de Dicionário de Dados ou violações de constraint através do bloco `try-catch`.

---
**Desenvolvido por:** Helem Almeida  
**Versão:** 1.0.0  

## ⚖️ Licença e Isenção de Responsabilidade
**Licença:** MIT

**Atenção:** Embora este seja um projeto de código aberto, o autor original **não possui qualquer responsabilidade** por danos diretos ou indiretos causados pelo uso, implementação ou falhas derivadas deste código. O uso é de inteira responsabilidade do implementador. Além disso, o autor **não assume a obrigatoriedade de prestar manutenção, suporte ou atualizações** para este projeto após a sua publicação.
