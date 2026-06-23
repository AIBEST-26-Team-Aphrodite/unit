package fs.cty.aphrodite.core.di

import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Module

@Module(includes = [NetworkModule::class])
@ComponentScan("fs.cty.aphrodite")
class UtilModule