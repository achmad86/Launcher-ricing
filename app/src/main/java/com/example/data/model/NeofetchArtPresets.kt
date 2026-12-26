package com.example.data.model

object NeofetchArtPresets {

    val archAscii = """
        /\
       /  \
      /\   \
     /      \
    /   ,,   \
   /   |  |  -\
  /_-''    ''-_\
    """.trimIndent()

    val tuxAscii = """
     .--.
    |o_o |
    |:_/ |
   //   \ \
  (|     | )
 /'\_   _/`\
 \___)=(___/
    """.trimIndent()

    val hyprAscii = """
   ╔════╗
   ║ >_ ║
   ╚═╦══╝
  ┌──╩───┐
  │HYPR  │
  │DROID │
  └──────┘
    """.trimIndent()

    val termAscii = """
  .----------.
  | $ _      |
  |          |
  | ~/rice   |
  '----------'
    /[====]\
   /________\
    """.trimIndent()

    fun asciiFor(logo: NeofetchLogo): String = when (logo) {
        NeofetchLogo.ARCH_ASCII -> archAscii
        NeofetchLogo.TUX_ASCII -> tuxAscii
        NeofetchLogo.HYPR_ASCII -> hyprAscii
        NeofetchLogo.TERM_ASCII -> termAscii
        NeofetchLogo.MASCOT_IMAGE -> hyprAscii
    }
}
