#include <iostream>
#include <string>
using namespace std;

bool isBinary(const string& bits)
{
    if (bits.empty())
        return false;

    for (char bit : bits)
    {
        if (bit != '0' && bit != '1')
            return false;
    }

    return true;
}

string divideByCRC(string bits, const string& divisor)
{
    for (size_t i = 0; i + divisor.length() <= bits.length(); i++)
    {
        if (bits[i] == '1')
        {
            for (size_t j = 0; j < divisor.length(); j++)
            {
                bits[i + j] =
                    (bits[i + j] == divisor[j]) ? '0' : '1';
            }
        }
    }

    return bits.substr(bits.length() - (divisor.length() - 1));
}

int main()
{
    string data, divisor, dividend, received;

    cout << "Enter Data Bits: ";
    cin >> data;

    cout << "Enter Divisor: ";
    cin >> divisor;

    if (!isBinary(data) || !isBinary(divisor))
    {
        cout << "Invalid input. Enter only 0s and 1s.\n";
        return 1;
    }

    if (divisor.length() < 2 || divisor[0] != '1' ||
        divisor.back() != '1')
    {
        cout << "Invalid divisor. It must have at least 2 bits and start and end with 1.\n";
        return 1;
    }

    dividend = data + string(divisor.length() - 1, '0');

    cout << "\nDividend: " << dividend;

    string crc = divideByCRC(dividend, divisor);

    cout << "\nCRC Bit : " << crc;
    string codeword = data + crc;
    cout << "\nCodeword transmitted: " << codeword;

    cout << "\n\nEnter Received Code: ";
    cin >> received;

    if (!isBinary(received))
    {
        cout << "Invalid received code. Enter only 0s and 1s.\n";
        return 1;
    }

    if (received.length() != codeword.length())
    {
        cout << "Invalid received code length. Expected "
             << codeword.length() << " bits.\n";
        return 1;
    }

    string remainder = divideByCRC(received, divisor);
    bool error = false;

    for (char bit : remainder)
    {
        if (bit == '1')
        {
            error = true;
            break;
        }
    }

    if (error)
        cout << "Error Detected\n";
    else
        cout << "No Error Detected\n";

    return 0;
}