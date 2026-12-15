# Validação incremental
1. JVM: contratos, resolução de tokens, estados e políticas. Lint e inventário de API/ABI como gates a implementar.
2. Screenshot JVM: avaliar layout e semântica usando Roborazzi se a stack for compatível; não representa refração AGSL. Goldens existentes só mudam com revisão.
3. Android emulador: workflow manual Catalog visual review baixa APK assinado de run bem-sucedido (SHA explícito), não compila nem publica. Captura o catálogo real em claro/escuro, diálogo e variação de aparência. SwiftShader não é GPU física. Guardar hierarquia e log de falha. Nunca usar o script em dispositivo real.
4. Hardware: aguardar acesso para validação óptica, performance, háptica e comportamento real. Não ativar experimentos por padrão.
5. Aprovação: proprietário decide arte final. Folio .13 permanece pinado; comparação futura antes/depois necessária antes de migrá-lo.
