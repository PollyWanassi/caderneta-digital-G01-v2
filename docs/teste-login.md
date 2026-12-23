Contas de teste (fictícias)
| Utilizador    | Palavra-passe   |
|---------------|-----------------|
| director    | Director#2026 |
| coordenador | Coord#2026    |

Casos de teste
| ID     | Passos | Resultado esperado | Resultado obtido | Estado |
|--------|--------|--------------------|------------------|--------|
| CT-L01 | Abrir / sem sessão | Vai para o ecrã de login | | Por testar |
| CT-L02 | Entrar com director e a palavra-passe certa | Entra e mostra «Sessão iniciada como director (DIRECTOR)» | | Por testar |
| CT-L03 | Entrar com a palavra-passe errada | «Utilizador ou palavra-passe incorrectos.» | | Por testar |
| CT-L04 | Entrar com um utilizador que não existe | A mesma mensagem que no CT-L03 | | Por testar |
| CT-L05 | Deixar um campo vazio | Mensagem a pedir os dois dados (o navegador também bloqueia) | | Por testar |
| CT-L06 | Clicar em «Terminar sessão» | Volta ao login; ao voltar atrás e recarregar, volta ao login | | Por testar |
| CT-L07 | Abrir /api/eu sem sessão | {"erro":"Sessão inválida ou expirada. Inicie sessão."} | | Por testar |
| CT-L08 | Entrar, esperar sem fazer nada e recarregar | Passado o limite, volta ao login | | Por testar |