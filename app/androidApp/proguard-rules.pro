# 崩溃记录里留下文件名和行号，配合 build/outputs/mapping 里的对照表还原。每次发布都要把对照表存好
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
