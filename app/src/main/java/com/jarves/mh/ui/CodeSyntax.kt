package com.jarves.mh.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

/** Editor palettes are intentionally independent from the app light/dark theme. */
enum class EditorPalette(val title: String) {
    MIDNIGHT("Midnight"),
    MONOKAI("Monokai"),
    SOLARIZED("Solarized"),
    DRACULA("Dracula"),
    LIGHT("Light"),
}

private data class SyntaxColors(
    val plain: Color,
    val comment: Color,
    val string: Color,
    val keyword: Color,
    val number: Color,
    val type: Color,
    val annotation: Color,
    val constant: Color,
)

private fun colorsFor(palette: EditorPalette): SyntaxColors = when (palette) {
    EditorPalette.MONOKAI -> SyntaxColors(Color(0xFFF8F8F2), Color(0xFF75715E), Color(0xFFE6DB74), Color(0xFFF92672), Color(0xFFAE81FF), Color(0xFFA6E22E), Color(0xFFA6E22E), Color(0xFFFD971F))
    EditorPalette.SOLARIZED -> SyntaxColors(Color(0xFF657B83), Color(0xFF93A1A1), Color(0xFF2AA198), Color(0xFF859900), Color(0xFFD33682), Color(0xFF268BD2), Color(0xFFB58900), Color(0xFFCB4B16))
    EditorPalette.DRACULA -> SyntaxColors(Color(0xFFF8F8F2), Color(0xFF6272A4), Color(0xFFF1FA8C), Color(0xFFFF79C6), Color(0xFFBD93F9), Color(0xFF8BE9FD), Color(0xFFFFB86C), Color(0xFF50FA7B))
    EditorPalette.LIGHT -> SyntaxColors(Color(0xFF24292F), Color(0xFF6E7781), Color(0xFF0A3069), Color(0xFFCF222E), Color(0xFF0550AE), Color(0xFF8250DF), Color(0xFF953800), Color(0xFF116329))
    EditorPalette.MIDNIGHT -> SyntaxColors(Color(0xFFE6EDF3), Color(0xFF8B949E), Color(0xFFA5D6FF), Color(0xFFFF7B72), Color(0xFFD2A8FF), Color(0xFF7EE787), Color(0xFFFFA657), Color(0xFFFFD580))
}

/** A practical registry covering 120+ filename extensions and language families. */
private val languageByExtension: Map<String, String> = buildMap {
    fun add(language: String, vararg extensions: String) { extensions.forEach { put(it, language) } }
    add("c", "c", "h", "i")
    add("cpp", "cc", "cp", "cpp", "cxx", "c++", "hh", "hpp", "hxx", "inl", "tpp")
    add("csharp", "cs", "csx")
    add("java", "java", "jav")
    add("kotlin", "kt", "kts")
    add("scala", "scala", "sc")
    add("groovy", "groovy", "gvy", "gy", "gsh")
    add("swift", "swift")
    add("objective-c", "m", "mm")
    add("rust", "rs")
    add("go", "go")
    add("dart", "dart")
    add("zig", "zig")
    add("nim", "nim", "nims")
    add("d", "d")
    add("fortran", "f", "f90", "f95", "f03", "f08", "for")
    add("ada", "ada", "adb", "ads")
    add("pascal", "pas", "pp", "inc")
    add("haskell", "hs", "lhs")
    add("ocaml", "ml", "mli")
    add("elixir", "ex", "exs")
    add("erlang", "erl", "hrl")
    add("clojure", "clj", "cljs", "cljc", "edn")
    add("lisp", "lisp", "lsp", "cl")
    add("scheme", "scm", "ss")
    add("prolog", "pl", "pro")
    add("julia", "jl")
    add("python", "py", "pyw", "pyi", "pyx")
    add("ruby", "rb", "rake", "gemspec")
    add("perl", "plx", "pm", "pod")
    add("php", "php", "phtml")
    add("lua", "lua")
    add("r", "r", "rds", "rmd")
    add("matlab", "m", "mat")
    add("octave", "oct")
    add("j", "ijs")
    add("javascript", "js", "jsx", "mjs", "cjs")
    add("typescript", "ts", "tsx", "mts", "cts")
    add("coffeescript", "coffee", "litcoffee")
    add("shell", "sh", "bash", "zsh", "fish", "ksh", "csh")
    add("powershell", "ps1", "psm1", "psd1")
    add("batch", "bat", "cmd")
    add("asm", "asm", "s", "S", "inc")
    add("wasm", "wat", "wast")
    add("solidity", "sol")
    add("vhdl", "vhd", "vhdl")
    add("verilog", "v", "sv", "svh")
    add("sql", "sql", "psql")
    add("graphql", "graphql", "gql")
    add("html", "html", "htm", "xhtml")
    add("css", "css", "scss", "sass", "less")
    add("xml", "xml", "xsd", "xsl", "xslt", "svg", "plist")
    add("json", "json", "jsonc", "json5")
    add("yaml", "yaml", "yml")
    add("toml", "toml")
    add("ini", "ini", "cfg", "conf", "properties", "env")
    add("docker", "dockerfile")
    add("make", "mk", "mak", "makefile")
    add("cmake", "cmake")
    add("gradle", "gradle")
    add("tex", "tex", "latex", "sty", "cls")
    add("markdown", "md", "markdown", "mdx")
    add("diff", "diff", "patch")
    add("protobuf", "proto")
    add("glsl", "glsl", "vert", "frag", "geom", "comp")
    add("solidity", "vy")
}

private val keywords = setOf(
    "as", "async", "await", "break", "case", "catch", "class", "const", "continue", "def", "default", "defer", "delete", "do", "else", "enum", "export", "extends", "extern", "final", "finally", "for", "from", "fun", "function", " get", "go", "if", "implements", "import", "in", "interface", "internal", "let", "match", "module", "namespace", "new", "null", "object", "override", "package", "private", "protected", "public", "raise", "return", "select", "self", "static", "struct", "super", "switch", "suspend", "this", "throw", "trait", "try", "type", "typeof", "using", "val", "var", "when", "where", "while", "with", "yield", "begin", "end", "then", "fi", "elif", "done", "echo", "lambda", "macro", "template", "open", "include", "require", "fn", "impl", "pub", "crate", "mod", "mut", "move", "ref", "unsafe", "SELECT", "FROM", "WHERE", "INSERT", "UPDATE", "DELETE", "CREATE", "TABLE", "AND", "OR", "NOT", "JOIN", "GROUP", "ORDER", "BY",
)
private val types = setOf("bool", "boolean", "byte", "char", "double", "float", "int", "integer", "long", "number", "object", "short", "string", "str", "uint", "u8", "u16", "u32", "u64", "i8", "i16", "i32", "i64", "void", "Any", "Unit", "String", "Int", "Long", "Float", "Double", "List", "Map", "Set", "Result", "Option")
private val constants = setOf("true", "false", "True", "False", "TRUE", "FALSE", "None", "nil", "NaN", "Infinity", "undefined", "null", "NULL")
private val tokenPattern = Regex("//[^\\n]*|/\\*[\\s\\S]*?\\*/|#[^\\n]*|--[^\\n]*|\\\"(?:\\\\.|[^\\\"])*\\\"|'(?:\\\\.|[^'\\'])*'|`(?:\\\\.|[^`])*`|\\b\\d+(?:\\.\\d+)?\\b|@[A-Za-z_][A-Za-z0-9_]*|\\b[A-Za-z_][A-Za-z0-9_]*\\b")

fun languageForFileName(fileName: String): String =
    languageByExtension[fileName.substringAfterLast('.', fileName).lowercase()]
        ?: languageByExtension[fileName.lowercase()]
        ?: "text"

fun editorSyntaxTransformation(fileName: String, palette: EditorPalette): VisualTransformation =
    SyntaxTransformation(languageForFileName(fileName), colorsFor(palette))

private class SyntaxTransformation(
    private val language: String,
    private val colors: SyntaxColors,
) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val builder = AnnotatedString.Builder(text.text)
        tokenPattern.findAll(text.text).forEach { match ->
            val token = match.value
            val color = when {
                token.startsWith("//") || token.startsWith("/*") || token.startsWith("#") || token.startsWith("--") -> colors.comment
                token.startsWith("\"") || token.startsWith("'") || token.startsWith("`") -> colors.string
                token.startsWith("@") -> colors.annotation
                token.firstOrNull()?.isDigit() == true -> colors.number
                token in constants -> colors.constant
                token in types -> colors.type
                token in keywords || token.lowercase() in keywords.map { it.lowercase() } -> colors.keyword
                else -> null
            }
            color?.let { builder.addStyle(androidx.compose.ui.text.SpanStyle(color = it), match.range.first, match.range.last + 1) }
        }
        return TransformedText(builder.toAnnotatedString(), OffsetMapping.Identity)
    }
}
