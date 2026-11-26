sed -i.bak '/refreshTokens {/,/}/c\
                    refreshTokens {\
                        val currentToken = secureStorage.getAuthToken()\
                        val sentToken = oldTokens?.accessToken\
                        if (!currentToken.isNullOrBlank() && currentToken != sentToken) {\
                            BearerTokens(currentToken, "")\
                        } else {\
                            secureStorage.clearTokens()\
                            null\
                        }\
                    }' /Applications/TechProjects/zaped/android/core/network/src/main/java/com/orblabs/zaped/network/client/KtorClientFactory.kt
