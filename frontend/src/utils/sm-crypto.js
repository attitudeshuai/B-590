/**
 * 国密加密工具
 * SM4: 对称加密
 */

const sm4 = require('sm-crypto').sm4

// SM4密钥（32个十六进制字符 = 16字节，需要与后端保持一致）
const SM4_KEY = '0123456789abcdef0123456789abcdef'

/**
 * SM4加密
 * @param {string} plainText 明文
 * @returns {string} 密文（十六进制）
 */
export function sm4Encrypt(plainText) {
  if (!plainText) return plainText
  try {
    return sm4.encrypt(plainText, SM4_KEY)
  } catch (e) {
    console.error('SM4加密失败:', e)
    throw new Error('加密失败')
  }
}

/**
 * SM4解密
 * @param {string} cipherText 密文（十六进制）
 * @returns {string} 明文
 */
export function sm4Decrypt(cipherText) {
  if (!cipherText) return cipherText
  try {
    return sm4.decrypt(cipherText, SM4_KEY)
  } catch (e) {
    console.error('SM4解密失败:', e)
    throw new Error('解密失败')
  }
}

export default {
  sm4Encrypt,
  sm4Decrypt
}
