package com.threedollar.common.base

import com.google.gson.Gson
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Response

suspend fun <T> Response<BaseResponse<T>>.toResultWrapper(
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
): ResultWrapper<T?> = withContext(dispatcher) {
    try {
        if (isSuccessful) toSuccessResult() else toErrorResult()
    } catch (throwable: Throwable) {
        ResultWrapper.NetworkError
    }
}

inline fun <T, R> ResultWrapper<T>.map(transform: (T) -> R): ResultWrapper<R> = when (this) {
    is ResultWrapper.Success -> ResultWrapper.Success(transform(value))
    is ResultWrapper.GenericError -> this
    ResultWrapper.NetworkError -> ResultWrapper.NetworkError
}

private fun <T> Response<BaseResponse<T>>.toSuccessResult(): ResultWrapper<T?> {
    val body = body()
    val resultCode = body?.resultCode
    return when {
        resultCode.isNullOrEmpty() -> ResultWrapper.Success(body?.data)
        resultCode.all(Char::isDigit) -> ResultWrapper.GenericError(resultCode.toInt(), body?.message)
        else -> ResultWrapper.GenericError(null, body?.message)
    }
}

private fun <T> Response<BaseResponse<T>>.toErrorResult(): ResultWrapper<T?> {
    val errorMessage = try {
        val errorBodyString = errorBody()?.string()
        if (!errorBodyString.isNullOrEmpty()) {
            Gson().fromJson(errorBodyString, BaseResponse::class.java).message ?: message()
        } else {
            message()
        }
    } catch (e: Exception) {
        message()
    }
    return ResultWrapper.GenericError(code(), errorMessage)
}
