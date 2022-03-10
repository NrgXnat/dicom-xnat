grammar RoutingLabels;

lines:           line+ EOF ;
line:            composite_label NEWLINE ;
composite_label: label (','label)* ;
label:           reg_exp | string_exp ;
string_exp:      STRING ;
reg_exp:         tag ':' regex (group_index)? replacement? default_exp?;
tag:             '(' HEX_WORD ',' HEX_WORD ')' ;
regex:           (.+?) ;
group_index:     ':' INT ;

match_string: (.*?) ;
replace_string: (.*?) ;
default_string: (.*?) ;

replacement: MATCH match_string REPLACE replace_string ;
default_exp: DEFAULT default_string ;

fragment INTDIGIT: [0-9] ;
fragment HEXDIGIT: INTDIGIT | [A-Fa-f] ;
NEWLINE:	'\r'? '\n' ;

HEX_WORD: HEXDIGIT HEXDIGIT HEXDIGIT HEXDIGIT ;
INT: INTDIGIT+ ;

MATCH:   ' t:' ;
REPLACE: ' r:' ;
DEFAULT: ' d:' ;

TEXT: .+? ;
STRING: '"' [a-zA-Z0-9 _-]+ '"' ;
