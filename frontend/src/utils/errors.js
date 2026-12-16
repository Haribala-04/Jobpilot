/** Normalises an Axios error into { message, fieldErrors } using the API's ErrorResponse shape. */
export function parseError(error) {
  const data = error?.response?.data
  if (!error?.response) {
    return { message: 'Cannot reach the server. Check that the backend is running and try again.', fieldErrors: {} }
  }
  return {
    message: data?.message || data?.error || 'Something went wrong. Please try again.',
    fieldErrors: data?.fieldErrors || {},
  }
}

export function errorMessage(error) {
  return parseError(error).message
}
