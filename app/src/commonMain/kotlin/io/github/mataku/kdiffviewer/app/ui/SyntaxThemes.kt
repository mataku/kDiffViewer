package io.github.mataku.kdiffviewer.app.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import io.github.mataku.compose.highlight.core.SyntaxTheme

val LightSyntaxTheme: SyntaxTheme = SyntaxTheme.GitHubLight.copy(baseStyle = SpanStyle())

val DarkSyntaxTheme: SyntaxTheme = SyntaxTheme.GitHubDark.copy(baseStyle = SpanStyle())

val NeonSyntaxTheme: SyntaxTheme = SyntaxTheme.GitHubDark.copy(
  baseStyle = SpanStyle(),
  keyword = SpanStyle(color = Color(0xFFFF3EA5), fontWeight = FontWeight.Bold),
  function = SpanStyle(color = Color(0xFF5CC8FF)),
  type = SpanStyle(color = Color(0xFFB388FF)),
  string = SpanStyle(color = Color(0xFFA8FF2E)),
  stringEscape = SpanStyle(color = Color(0xFF7FF5E0)),
  number = SpanStyle(color = Color(0xFFFFE14D)),
  boolean = SpanStyle(color = Color(0xFFFFE14D)),
  comment = SpanStyle(color = Color(0xFF8581AB)),
  constant = SpanStyle(color = Color(0xFFFFE14D)),
  property = SpanStyle(color = Color(0xFF7FF5E0)),
  variable = null,
  namespace = SpanStyle(color = Color(0xFFFF3EA5)),
  operator = SpanStyle(color = Color(0xFFFF3EA5)),
  punctuation = null,
  tag = SpanStyle(color = Color(0xFFFF3EA5)),
  attribute = SpanStyle(color = Color(0xFF7FF5E0)),
)
