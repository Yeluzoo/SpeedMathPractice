package com.example.SpeedMath.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.SpeedMath.practice.*
import com.example.SpeedMath.ui.theme.MainScreen
import com.example.SpeedMath.ui.theme.StatisticsScreen
import com.example.SpeedMath.ui.theme.PracticeScreen



@Composable
fun AppNavHost() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Main.route
    ) {

        composable("statistics") {
            StatisticsScreen(
                onBack = { navController.popBackStack() }
            )
        }



        composable(Screen.Main.route) {
            MainScreen(
                onStartPractice = { type ->
                    navController.navigate(Screen.Practice.createRoute(type))
                },
                onOpenStatistics = {
                    navController.navigate("statistics")
                }
            )
        }


        composable(
            route = Screen.Practice.route,
            arguments = listOf(
                navArgument("type") { type = NavType.StringType }
            )
        ) { backStackEntry ->

            val type = backStackEntry.arguments?.getString("type") ?: return@composable

            val generator = when (type) {
                "two_add_sub" -> TwoDigitAddSub()
                "make_hundred" -> MakeHundred()
                "three_digit_add" -> ThreeDigitAddition()
                "three_digit_add_sub" -> ThreeDigitAddSub()
                "mixed_add_sub" -> MixedAddSub()
                "three_digit_mul_one" -> ThreeDigitMultiplyOneDigit()
                "two_digit_mul_15" -> TwoDigitMultiply15()
                "common_squares" -> CommonSquares()
                "three_digit_div_two" -> ThreeDigitDivideTwoDigit()
                "five_digit_div_three" -> FiveDigitDivideThreeDigit()
                "three_digit_sub" -> ThreeDigitSubtraction()
                "multi_add" -> MultiNumberAddition()
                "two_digit_mul_one" -> TwoDigitMultiplyOneDigit()
                "two_digit_mul_11" -> TwoDigitMultiply11()
                "two_digit_mul_two" -> TwoDigitMultiplyTwoDigit()
                "three_digit_div_one" -> ThreeDigitDivideOneDigit()
                "multi_estimation" -> MultiplicationEstimation()
                "three_div_four" -> ThreeDigitDivideFourDigit()
                "truncated_division" -> TruncatedDivision() // 【这里新增】
                "da_rate" -> DataAnalysisGenerator(AnalysisMode.FIND_RATE)       // 求增长率
                "da_present" -> DataAnalysisGenerator(AnalysisMode.FIND_PRESENT) // 求现期
                "da_base" -> DataAnalysisGenerator(AnalysisMode.FIND_BASE)       // 求基期
                "da_mixed" -> DataAnalysisGenerator(AnalysisMode.MIXED)          // 混合随机
                "growth_amount" -> GrowthAmount()
                "characteristic_fraction" -> CharacteristicFraction()
                "fraction_decimal" -> FractionDecimalConversion()
                "split_percent" -> SplitPercentPractice()
                else -> TwoDigitAddSub() // 默认回退到两位数加减
            }

            val controller = remember {
                PracticeController(generator)
            }

            PracticeScreen(controller = controller)
        }
    }
}